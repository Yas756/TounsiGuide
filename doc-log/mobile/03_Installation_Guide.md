# Installation guide (step by step)

## 0. What you need
- Windows PC with **Docker Desktop** (for the backend) and **Android Studio** (Ladybug 2024.2 or newer).
- One folder holds everything: `Projet d'integration\TounsiGuide-SOA+Mobile`
  - `SOA-app`: the backend (Docker Compose). Its `.env` keeps the Docker project name `tounsiguide_soa_rules_application`, so the existing data (posts, accounts, media) is reused.
  - `mobile-app`: the Android project.
- (`log\` keeps the archived versions. Don't run or edit anything there.)

## 1. Start the backend
Open PowerShell in the backend folder:
```powershell
cd "$HOME\Desktop\Projet d'integration\TounsiGuide-SOA+Mobile\SOA-app"
docker compose up -d
# Stop it later with: docker compose stop   (NEVER add -v: it deletes the data)
# Only if the images are missing: docker compose up -d --build
# Only on an EMPTY database (the seed wipes data): 39 accounts, password Test1234!
docker compose cp docs/test-data/01_wipe_and_seed.sql mysql:/tmp/seed.sql
docker compose exec -T mysql sh -c "mysql -uroot -proot --default-character-set=utf8mb4 < /tmp/seed.sql"
```
Wait about 2 minutes (a 503 in the first ~20 s is normal while the gateway finds the services), then check in a PC browser:
- http://localhost:8080/api/v1/posts?page=0&size=1 should return JSON (gateway OK).
- http://localhost:8180/realms/tounsiguide should return JSON (Keycloak OK).

## 2. Open the project in Android Studio
1. **File > Open…** and choose `TounsiGuide-SOA+Mobile\mobile-app` (the one with `settings.gradle.kts`).
2. Accept "Trust project". Gradle sync starts and downloads Gradle 8.9 and the libraries (a few minutes the first time, internet needed).
3. If Android Studio offers to upgrade the Android Gradle Plugin, choose **"Don't remind me"** and don't upgrade the day before the demo.
4. If it asks for **SDK Platform 35**, click the install link in the error (or use SDK Manager > Android 15.0 "VanillaIceCream").

## 3a. Run on the emulator (main demo)
1. **Tools > Device Manager > + > Create Virtual Device > Pixel 7 > Next**.
2. System image: **API 34 "UpsideDownCake", Google APIs, x86_64**, then Download, Next, Finish.
3. In `network/ApiConfig.kt`, check that `USE_EMULATOR = true`. The app then calls `10.0.2.2`, which is the emulator's name for your PC.
4. Select the Pixel 7 in the toolbar and click **Run ▶**.
5. Log in with `amira@tounsiguide.test` / `Test1234!` (member) or `admin@tounsiguide.test` / `Test1234!`.

Quick check of the network from the emulator: open Chrome in the emulator and go to `http://10.0.2.2:8080/api/v1/posts?page=0&size=1`.

## 3b. Run on a physical phone (backup)
1. PC: `ipconfig` → read **Adresse IPv4** of the Wi-Fi adapter (it was `10.115.55.113` on 2026-12-02; it can change).
2. `network/ApiConfig.kt`: `USE_EMULATOR = false` and `PHONE_SERVER_IP = "10.115.55.113"`.
3. `res/xml/network_security_config.xml`: replace `192.168.1.10` with the same IP.
4. Phone and PC on the **same Wi-Fi**. If the school Wi-Fi blocks devices from seeing each other, turn on the phone's hotspot and connect the PC to it, then run `ipconfig` again for the new IP.
5. Windows firewall: open PowerShell **as administrator**:
   ```powershell
   New-NetFirewallRule -DisplayName "TounsiGuide 8080" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow
   New-NetFirewallRule -DisplayName "TounsiGuide 8180" -Direction Inbound -Protocol TCP -LocalPort 8180 -Action Allow
   ```
6. Phone: Settings > About > tap "Build number" 7 times, then Developer options > **USB debugging** on. Plug in with USB, accept the prompt, choose the phone in Android Studio, **Run ▶**.
7. Check from the phone's browser: `http://10.115.55.113:8080/api/v1/posts?page=0&size=1`.

## 4. Why no backend change is needed
- **CORS** is a browser rule. A native Android app doesn't send an `Origin` header, so the gateway's CORS list doesn't apply.
- Docker publishes `8080` and `8180` on all of the PC's network interfaces, so they're reachable from `10.0.2.2` or the LAN IP.
- Keycloak has `KC_HOSTNAME=http://localhost:8180`, so every token says `iss = http://localhost:8180/realms/tounsiguide`, which is exactly what the gateway expects, even when the app reached Keycloak through `10.0.2.2` or the LAN IP.
- The Keycloak client `tounsiguide-mobile` already exists, is public (no secret in the app) and has "Direct access grants" turned on (password login).

## 5. Troubleshooting
| Symptom | Cause | Fix |
|---|---|---|
| "Impossible de joindre le serveur" on login | Backend not started, wrong IP, or firewall | Check the URLs in step 1 from the device's browser. Check `USE_EMULATOR`. |
| `CLEARTEXT communication … not permitted` in Logcat | IP not listed in `network_security_config.xml` | Put the same IP as `PHONE_SERVER_IP`. |
| "E-mail ou mot de passe incorrect" | Wrong account or Keycloak realm not imported | Use `amira@tounsiguide.test` / `Test1234!`. Check http://localhost:8180. |
| Feed OK but posting says "Session expirée" | Token expired (15 min) or rejected | Log in again. If it repeats, check that the containers use `AUTH_MODE=keycloak` (the default in compose). |
| Gradle sync fails on a version | No internet, or Android Studio too old | Update Android Studio, or tell Claude the exact error. |
