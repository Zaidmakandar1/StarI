# StarI Firebase Setup (Cloud Catalog)

This project now supports Firebase Firestore for product catalog data.
If Firebase config is missing or invalid, it automatically falls back to local Room data.

## 1) Create Firebase Project

1. Open Firebase Console.
2. Create a project.
3. Add Android app with package name: `com.example.inventory`.
  - This must match `applicationId` in `app/build.gradle.kts`.
4. Download `google-services.json` for this Android app.

## 2) Add google-services.json

1. Place the downloaded file at: `app/google-services.json`
2. Sync Gradle so the Google Services plugin reads it.

## 3) Firestore

1. Enable Cloud Firestore in Native mode.
2. Create collection: `products` (or run app once and let it seed automatically).
3. Customer records are user-scoped under: `users/{uid}/customers`.

Expected product document fields:
- id (number)
- name (string)
- brand (string)
- category (string)
- price (number)
- description (string)
- inStock (number)

Expected customer document fields (`users/{uid}/customers/{customerId}`):
- id (number)
- name (string)
- phoneNumber (string)
- dateOfVisit (string)
- rightSph, rightCyl, rightAxis, rightAdd (string)
- leftSph, leftCyl, leftAxis, leftAdd (string)
- pd (string)
- notes (string)

## 4) Security Rules (Dev only)

Use permissive rules only during development:

```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

Before production, replace with authenticated and role-based rules.

## 6) Data source behavior in app

- Firebase is the primary source for products and customers.
- Room is retained as a local fallback when Firebase config/network/session is unavailable during development.

## 5) If you change package name later

If you later change `applicationId`, update Firebase by either:

1. Adding a new Android app in Firebase with the new package name, then
2. Download the new `google-services.json` for that package and replace `app/google-services.json`.
