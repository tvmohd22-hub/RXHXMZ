# Smart TV Connect

Phase 2 foundation for a new Windows Sender and Android TV Receiver. The Stitch ZIP and Arabic requirements document are preserved as the visual and functional references; no legacy project files are used.

## Phase 2 status
- Windows Sender source: WPF/.NET 8 foundation with live connection/session state model, WebSocket client, pairing-code validation flow, and UI states that do not claim a display is connected until a connection event is received.
- Android TV Receiver source: Kotlin/Android foundation with generated pairing code, D-pad/Back handling, local NSD advertisement scaffold, and a receiver state screen.
- Shared protocol: versioned message envelope with device/session/request identifiers and first-frame confirmation state.

This phase does **not** claim real-TV or Windows-hardware validation. The current sandbox lacks Windows, Android SDK, ADB, and a physical Android TV.
