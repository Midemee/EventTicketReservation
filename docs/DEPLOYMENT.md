# Deployment

Target: Ubuntu 24.04 machine (my laptop, because no VPS was available). Docker Compose runs the four services, host Nginx is in front, ngrok provides the public HTTPS URL, and a GitHub Actions self-hosted runner deploys on every push to `main`.

Live URL: https://unlisted-apply-macaw.ngrok-free.dev

```
browser --HTTPS--> ngrok --> host Nginx :80 --> 127.0.0.1:3000 (frontend Nginx) --/api--> backend:8080
push to main --> GitHub Actions (backend + frontend jobs) --> deploy job on the self-hosted runner --> deploy/deploy.sh
```

All container ports are bound to `127.0.0.1`, so only host Nginx is reachable.

Two copies of the repo live on the machine:

| Folder | Purpose |
|---|---|
| `~/Downloads/event-ticketing` | development: edit, commit, push |
| `~/Documents/EventTicketReservation` | production: only `main`, updated by the deploy job. Never edited by hand. |

## 1. Production copy and first manual deploy (once)

Requirements: Docker with Compose, and the user in the `docker` group.

```bash
git clone https://github.com/Midemee/EventTicketReservation.git ~/Documents/EventTicketReservation
cd ~/Documents/EventTicketReservation
git config credential.helper store      # the private repo needs a saved login for unattended git pull
cp .env.example .env && nano .env       # set a strong DB_PASSWORD
./deploy/deploy.sh
```

`deploy.sh` pulls `main`, rebuilds and restarts the containers, and waits until `/actuator/health` is UP. Only one copy can run at a time (both use ports 3000 and 8080), so run `docker compose down` in the development copy first.

## 2. Host Nginx (once)

```bash
sudo apt install -y nginx
sudo cp deploy/nginx/mide-events.conf /etc/nginx/sites-available/
sudo ln -s /etc/nginx/sites-available/mide-events.conf /etc/nginx/sites-enabled/
sudo rm /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx
```

`server_name` in the config is the ngrok domain. Check:

```bash
curl -s -o /dev/null -w "%{http_code}\n" -H "Host: unlisted-apply-macaw.ngrok-free.dev" http://localhost   # 200
```

## 3. HTTPS with ngrok (once)

The machine is behind a home router, so the internet cannot reach it directly. ngrok keeps an outbound connection open, gives a static HTTPS domain, and forwards requests to host Nginx. Install it with apt (no snap needed):

```bash
curl -sSL https://ngrok-agent.s3.amazonaws.com/ngrok.asc | sudo tee /etc/apt/trusted.gpg.d/ngrok.asc >/dev/null
echo "deb https://ngrok-agent.s3.amazonaws.com bookworm main" | sudo tee /etc/apt/sources.list.d/ngrok.list
sudo apt update && sudo apt install -y ngrok
ngrok config add-authtoken <token from the ngrok dashboard>
ngrok http --url=unlisted-apply-macaw.ngrok-free.dev 80
```

The terminal running `ngrok http` must stay open. The free domain is in the ngrok dashboard under Domains.

## 4. Automatic deploys (once)

**Self-hosted runner:** GitHub repo -> Settings -> Actions -> Runners -> New self-hosted runner -> Linux x64. Run the shown download and `./config.sh` commands in `~/Documents/actions-runner`, then install it as a service:

```bash
cd ~/Documents/actions-runner
sudo ./svc.sh install
sudo ./svc.sh start
sudo ./svc.sh status    # active (running); GitHub shows the runner as Idle
```

**Secrets and variables:** GitHub repo -> Settings -> Secrets and variables -> Actions:

| Kind | Name | Value |
|---|---|---|
| Secret | `DB_PASSWORD` | the database password (must match the one the database was created with) |
| Variable | `DEPLOY_ENABLED` | `true` |

The `deploy` job in `.github/workflows/ci.yml` runs only on a push to `main`, only after the `backend` and `frontend` jobs pass, and only when `DEPLOY_ENABLED` is `true`. It runs on the self-hosted runner, writes `.env` from the `DB_PASSWORD` secret, and runs `./deploy/deploy.sh` in the production copy. The CI test job also reads `DB_PASSWORD` from the secret, so no password is written in the repo.

## 5. Check a deploy

- GitHub -> Actions -> the run -> `deploy` job -> Deploy step ends with `Deployed: backend is UP`.
- `ls -l ~/Documents/EventTicketReservation/.env` shows the time of the deploy.
- https://unlisted-apply-macaw.ngrok-free.dev loads the app.

## On a real VPS instead

The same setup works on a VPS with a public IP: skip ngrok, point a domain at the server, and get a certificate with `sudo certbot --nginx -d <domain>`. The runner, secrets and `deploy.sh` stay the same.
