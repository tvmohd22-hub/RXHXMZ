# Smart TV Connect Protocol v1

Every control message contains `type`, `protocolVersion`, `deviceId`, `connectionId`, `sessionId`, `requestId`, and `timestampUtc`.

Required receiver acknowledgements:
- `PairingAccepted`
- `SessionAccepted`
- `FirstFrameDisplayed` — only this event allows Sender to display broadcast success.
- `InputApplied`
- `SessionEnded`
- `Error`

Input events are intentionally scoped to a session and are only enabled when the receiver reports that the active content supports interaction.
