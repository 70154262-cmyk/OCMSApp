# OCMS: native Android app

Java, XML layouts and SQLite. No server, no website and no libraries.

## Run it in Android Studio (Windows)

1. Right-click `OCMSApp.zip`, then **Extract All**.
2. Open Android Studio (a recent version). Choose **File > Open**.
3. Select the `OCMSApp` folder that directly contains `settings.gradle`. Click **OK**, then **Trust Project**.
4. Stay online and wait for "Gradle sync" to finish. The first time downloads a few files. If it offers to install Android SDK 36, accept.
5. Open **Device Manager** on the right, click **+**, then **Create Virtual Device**. Pick a Pixel phone, download the suggested system image and finish.
6. Choose that phone at the top and press the green **Run** button. The phone appears in the side panel with the app open.

## Demo logins

| Role | Login | Password |
|---|---|---|
| Citizen | citizen@example.com | citizen123 |
| Admin (menu, then Admin login) | admin | admin123 |

Change the admin password in `data/Database.java` before real use.

## Where things are

- `app/src/main/java/com/ocms/app/ui`: one Java file for each screen
- `app/src/main/java/com/ocms/app/data`: the database and its records
- `app/src/main/java/com/ocms/app/util`: login session, password hashing, input checks
- `app/src/main/res/layout`: the design of each screen (XML)
- `app/src/main/res/drawable`: icons and the street picture
