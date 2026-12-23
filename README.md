# First Hello

A clickable Android prototype that helps a new messenger user start one real conversation, and gives them a reason to come back for the reply.

## Try it

- **In the browser:** https://appetize.io/app/b_ac3bp7fxuqxllazqqbrtu3kywi
- **On a phone:** download `app-debug.apk` from the [latest release](../../releases/latest)

## Flow

1. Choose who to talk to: people you know, or someone new.
2. Pick a suggested person and send the ready-made message, or edit it.
3. Choose whether to be notified about the reply.
4. Tap **Skip to tomorrow**, then open the notification to continue the chat.

## Built with

Kotlin, Jetpack Compose, Material 3, ViewModel and StateFlow.

## Project structure

```text
app/src/main/java/com/firsthello/app/
├── MainActivity.kt
├── analytics/      Event definitions and tracker
├── data/           People repository and sample data
├── model/          Goal, person and message models
├── notification/   Reply notification
└── ui/
    ├── component/  Reusable Compose components
    ├── screen/     Goal, Say hello and Chat screens
    └── theme/      Colors, shapes and color schemes
```

## Run locally

```bash
./gradlew testDebugUnitTest
./gradlew installDebug
```

## Design decisions

- Notification permission is requested after the first message, when its value is clear.
- The interface is driven by one immutable state object.
- Data and analytics sit behind interfaces, so real services can replace the samples.
- Analytics events are written to Logcat under `FirstHelloAnalytics`.
- Predictive back is enabled.

## Limitations

People, messages and the next-day reply are sample data. There is no backend, and state is kept in memory only.