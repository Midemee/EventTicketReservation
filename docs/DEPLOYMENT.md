# Deployment

Target: Ubuntu 24.04 server, Docker Compose runs the four services, host Nginx in front, HTTPS via Let's Encrypt.
Domain: `mide-events.duckdns.org`.

```
browser -> host Nginx :80/:443 -> 127.0.0.1:3000 (frontend Nginx) -> /api -> backend:8080
```

All container ports are bound to `127.0.0.1`, so only host Nginx is reachable from the internet.

## 1. Server setup (once)

```bash
sudo apt update && sudo apt install -y git nginx curl
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER   # log out and back in
```

Oracle Cloud only: open ports 80/443 in the VCN Security List (ingress, TCP, `0.0.0.0/0`) and on the server:

```bash
sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 80 -j ACCEPT
sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 443 -j ACCEPT
sudo netfilter-persistent save
```

## 2. Get the code (once)

The repo is private, so the server gets a read-only deploy key:

```bash
ssh-keygen -t ed25519 -f ~/.ssh/id_ed25519 -N ""
cat ~/.ssh/id_ed25519.pub   # GitHub repo -> Settings -> Deploy keys -> Add (read-only)
git clone git@github.com:Midemee/EventTicketReservation.git ~/event-ticketing
cd ~/event-ticketing
cp .env.example .env && nano .env   # set a strong DB_PASSWORD
```

## 3. Deploy

```bash
./deploy/deploy.sh
```

Pulls `main`, rebuilds and restarts the containers, waits until `/actuator/health` is UP.

## 4. Nginx + HTTPS (once)

```bash
sudo cp deploy/nginx/mide-events.conf /etc/nginx/sites-available/
sudo ln -s /etc/nginx/sites-available/mide-events.conf /etc/nginx/sites-enabled/
sudo rm /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx

sudo apt install -y certbot python3-certbot-nginx
sudo certbot --nginx -d mide-events.duckdns.org
```

DuckDNS must point `mide-events` at the server's public IP first. Certbot adds the HTTPS block and the HTTP -> HTTPS redirect, and renews automatically.

## 5. Automatic deploys from GitHub Actions

The `deploy` job in `.github/workflows/ci.yml` runs after both test jobs pass, only on a push to `main`, and only when the repository variable `DEPLOY_ENABLED` is `true`. It SSHes into the server and runs `./deploy/deploy.sh`.

GitHub repo -> Settings -> Secrets and variables -> Actions:

| Kind | Name | Value |
|---|---|---|
| Secret | `VPS_HOST` | server public IP |
| Secret | `VPS_USER` | `ubuntu` |
| Secret | `VPS_SSH_KEY` | private key that can SSH into the server |
| Variable | `DEPLOY_ENABLED` | `true` |

Until a server exists, `DEPLOY_ENABLED` is unset and the job is skipped, so pushes to `main` stay green.
