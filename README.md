# Namma Metro Sahaya

Offline-first Android app for first-time Bengaluru Metro users, built with Kotlin, XML layouts, Material 3 components, local JSON data, BFS route search, Kannada/English switching, exit finder, visual travel guide, real local guide photos, and Text-to-Speech route guidance.

Open this folder in Android Studio and run the `app` configuration. The project stores all station, route, exit, and guide assets locally, so the app works without internet after installation.

Offline data now includes 83 operational stations across Purple, Green, and Yellow lines. The fare rule is based on a 2025 station-count fare table stored in app logic. Verified exit landmarks are included where available; otherwise the data uses safe station entry/exit labels instead of pretending unverified gate destinations are official.

Image credits are stored in `app/src/main/assets/image_credits.txt`.
