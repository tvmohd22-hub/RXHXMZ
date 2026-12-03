using System.Net.WebSockets;
using System.Text;
using System.Text.Json;
using System.IO;
namespace SmartTvConnect.Sender.Protocol;
public enum SessionState { Disconnected, Connecting, Connected, Negotiating, Streaming, ReceiverConfirmedFirstFrame, Ended, Failed }
public sealed class ProtocolEnvelope { public string Type { get; set; } = ""; public int ProtocolVersion { get; set; } = 1; public string DeviceId { get; set; } = ""; public string ConnectionId { get; set; } = ""; public string SessionId { get; set; } = Guid.NewGuid().ToString("N"); public string RequestId { get; set; } = Guid.NewGuid().ToString("N"); public DateTime TimestampUtc { get; set; } = DateTime.UtcNow; public string? PayloadJson { get; set; } }
public sealed class ReceiverSession
{
    private ClientWebSocket? _socket; public SessionState State { get; private set; } = SessionState.Disconnected; public event EventHandler<SessionState>? StateChanged; public event EventHandler<string>? ReceiverMessage;
    private void Set(SessionState s) { State = s; StateChanged?.Invoke(this, s); }
    public async Task ConnectAsync(string host, int port, string pairingCode) { try { Set(SessionState.Connecting); _socket = new ClientWebSocket(); await _socket.ConnectAsync(new Uri($"ws://{host}:{port}"), CancellationToken.None); Set(SessionState.Negotiating); await SendJsonAsync(new { type="Pair", pairingCode, sessionId=Guid.NewGuid().ToString("N") }); _ = ReceiveLoopAsync(); } catch { Set(SessionState.Failed); throw; } }
    private async Task ReceiveLoopAsync() {
        if (_socket is null) return;
        var buffer = new byte[64 * 1024];
        while (_socket.State == WebSocketState.Open) {
            using var message = new MemoryStream();
            WebSocketReceiveResult result;
            do {
                result = await _socket.ReceiveAsync(buffer, CancellationToken.None);
                if (result.MessageType == WebSocketMessageType.Close) { Set(SessionState.Ended); return; }
                message.Write(buffer, 0, result.Count);
            } while (!result.EndOfMessage);
            var text = Encoding.UTF8.GetString(message.ToArray());
            ReceiverMessage?.Invoke(this, text);
            using var doc = JsonDocument.Parse(text);
            var type = doc.RootElement.GetProperty("type").GetString();
            if (type == "PairingAccepted") Set(SessionState.Connected);
            else if (type == "ContentDisplayed") Set(SessionState.Streaming);
            else if (type == "Error") Set(SessionState.Connected);
            else if (type == "SessionEnded") Set(SessionState.Ended);
        }
        Set(SessionState.Disconnected);
    }
    public async Task SendImageAsync(string path) { var bytes = await File.ReadAllBytesAsync(path); await SendJsonAsync(new { type="image", base64=Convert.ToBase64String(bytes), fileName=Path.GetFileName(path) }); }
    public Task SendUrlAsync(string url) => SendJsonAsync(new { type="url", url });
    public Task SendInputAsync(string key) => SendJsonAsync(new { type="input", key });
    private async Task SendJsonAsync(object message) { if (_socket?.State != WebSocketState.Open) throw new InvalidOperationException("Receiver is not connected"); var data=Encoding.UTF8.GetBytes(JsonSerializer.Serialize(message)); await _socket.SendAsync(data, WebSocketMessageType.Text, true, CancellationToken.None); }
    public async Task EndAsync() { if (_socket is not null && _socket.State == WebSocketState.Open) { await SendJsonAsync(new { type="EndSession" }); await _socket.CloseAsync(WebSocketCloseStatus.NormalClosure,"session-ended",CancellationToken.None); } _socket?.Dispose(); _socket=null; Set(SessionState.Ended); }
}
