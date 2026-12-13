# CampusBite Spring Boot backend

This local backend serves the Android app's Retrofit API and stores data in a file-backed H2 database. You do not need to install MySQL to develop or run the app locally. H2's database files are created under `backend/data/` the first time the server starts.

## Requirements

- Java 17 or newer (`java -version`)
- Internet access the first time Gradle downloads Spring Boot and dependencies

The project uses the repository's Gradle wrapper, so a separate Gradle installation is not required.

## Run it on Windows

From the CampusBite project root, run:

```powershell
.\gradlew.bat -p backend bootRun
```

Leave that terminal open while using the Android app. The server listens on port 8080. The Android emulator is already configured to reach the host computer at `http://10.0.2.2:8080/`. A physical phone needs the computer's LAN IP instead, supplied to the Android build with `-PCAMPUSBITE_API_URL=http://YOUR-COMPUTER-IP:8080/`.

The menu is seeded with the app's sample dishes at first startup. Orders and menu rows persist across restarts in H2; no sample orders are generated.

## API

| Method | Route | Purpose |
| --- | --- | --- |
| GET | `/api/menu` | Available menu items |
| POST | `/api/orders` | Create an order using menu item IDs and quantities |
| GET | `/api/orders/{id}` | Retrieve one order |
| GET | `/api/orders/student/{studentId}` | Retrieve a student's order history |
| GET | `/api/orders` | Staff order queue |
| PATCH | `/api/orders/{id}/status` | Set `PLACED`, `PREPARING`, `READY`, or `COMPLETED` |

Example create request:

```json
{
  "studentName": "Asha Patel",
  "studentId": "STU-2401",
  "pickupTime": "Mon, 12:30 PM",
  "items": [{ "menuItemId": "masala_dosa", "quantity": 1 }]
}
```

The backend looks up current menu prices and calculates the total itself; it does not trust a total supplied by the app. This is a local learning setup and does not include login or staff authorization yet.
