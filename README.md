# 🛡️ BrowserLock — Parental Browser Settings Lock

Prevents kids from changing Brave browser DNS settings or accessing Android Settings.
PIN-protected. Runs independently on the phone. No Dev Options required after install.

---

## How to Build the APK (Free, using Android Studio)

### Step 1 — Install Android Studio
Download free from: https://developer.android.com/studio
Install and open it.

### Step 2 — Open This Project
1. In Android Studio: File → Open
2. Select the `BrowserLock` folder
3. Wait for Gradle sync to finish (2-3 minutes first time)

### Step 3 — Build the APK
1. Menu: Build → Build Bundle(s) / APK(s) → Build APK(s)
2. Wait for build to complete
3. Click "locate" in the popup — APK is at:
   `BrowserLock/app/build/outputs/apk/debug/app-debug.apk`

### Step 4 — Install on the Kid's Phone
**Option A (USB):**
- Connect phone, enable USB Debugging ONCE
- Android Studio → Run → Run 'app'
- After install, disable USB Debugging again

**Option B (File transfer):**
- Copy the APK to the phone via USB or WhatsApp/email to yourself
- On phone: tap the APK file → Install
- Allow "Install from unknown sources" when prompted (one time only)

---

## First-Time Setup on the Phone

1. Open **BrowserLock** app
2. Tap **"Activate Device Admin"** → confirm on the next screen
3. Tap **"Change PIN / Settings"**
4. Set your parent PIN (4+ digits)
5. Optionally enter your NextDNS hostname (e.g. `abc123.dns.nextdns.io`)
6. Tap Save

---

## How to Use

### Lock the device:
1. Open BrowserLock
2. Enter your PIN
3. Tap **LOCK SETTINGS**

Now the kid cannot:
- Open Android Settings
- Change Brave's DNS
- Install other browsers (Chrome/Firefox blocked)

### Unlock temporarily (e.g. to update settings yourself):
1. Open BrowserLock
2. Enter your PIN
3. Tap **UNLOCK SETTINGS**

---

## What It Does Technically

| Feature | How |
|---|---|
| Blocks Android Settings app | Device Admin API |
| Blocks other browsers | Foreground monitor service |
| Survives reboot | Boot receiver restarts the service |
| PIN protected | SHA-256 hashed, stored locally |
| Runs in background | Foreground service (shown in notification bar) |

---

## Limitations

- A determined kid who knows to do a **factory reset** can bypass it
- The foreground service shows a persistent notification (required by Android)
- Brave's *internal* DNS settings field can still be tapped — but the monitoring
  service will detect if Settings app is opened and redirect back to BrowserLock
- For full DNS lock, set NextDNS at router level too

---

## Recommended Setup

1. Install BrowserLock + activate Device Admin
2. Set NextDNS in Brave's custom DNS field manually (as parent)
3. Lock with BrowserLock
4. Set NextDNS on home router too as backup

This gives you two layers: DNS filtering + settings lock.
