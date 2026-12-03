using System.Windows; using Microsoft.Win32; using SmartTvConnect.Sender.Protocol;
namespace SmartTvConnect.Sender;
public partial class MainWindow : Window
{
 private readonly ReceiverSession _session = new();
 public MainWindow(){InitializeComponent();_session.StateChanged += (_,s)=>Dispatcher.Invoke(()=>ApplyState(s));_session.ReceiverMessage += (_,m)=>Dispatcher.Invoke(()=>PreviewText.Text=m);}
 private void ApplyState(SessionState s){StateText.Text=s.ToString(); ConnectionSummary.Text=s is SessionState.Connected or SessionState.Streaming or SessionState.ReceiverConfirmedFirstFrame ? "1 connected" : "0 connected"; EndButton.IsEnabled=s is not SessionState.Disconnected and not SessionState.Ended and not SessionState.Failed;}
 private async void Connect_Click(object sender,RoutedEventArgs e){if(!int.TryParse(PortBox.Text,out var port)||PairingCodeBox.Text.Length!=6){MessageBox.Show("Enter a valid port and the 6-digit TV pairing code.");return;} try{await _session.ConnectAsync(HostBox.Text.Trim(),port,PairingCodeBox.Text.Trim());}catch(Exception ex){MessageBox.Show($"Connection failed: {ex.Message}");}}
 private async void SendImage_Click(object sender,RoutedEventArgs e){var d=new OpenFileDialog{Filter="Images|*.png;*.jpg;*.jpeg;*.webp"};if(d.ShowDialog()!=true)return;try{await _session.SendImageAsync(d.FileName);}catch(Exception ex){MessageBox.Show($"Image send failed: {ex.Message}");}}
 private async void SendUrl_Click(object sender,RoutedEventArgs e){var dialog=new UrlDialog();if(dialog.ShowDialog()==true)try{await _session.SendUrlAsync(dialog.Url);}catch(Exception ex){MessageBox.Show($"URL send failed: {ex.Message}");}}
 private async void EndSession_Click(object sender,RoutedEventArgs e)=>await _session.EndAsync(); private void PairDisplay_Click(object sender,RoutedEventArgs e)=>PairingCodeBox.Focus();
}
public sealed class UrlDialog : Window { public string Url {get;private set;}=""; public UrlDialog(){Title="Open URL";Width=500;Height=150;var p=new System.Windows.Controls.StackPanel{Margin=new Thickness(16)};var t=new System.Windows.Controls.TextBox{Text="https://",Height=30};var b=new System.Windows.Controls.Button{Content="Open",Padding=new Thickness(12),Margin=new Thickness(0,8,0,0)};b.Click+=(s,e)=>{Url=t.Text;DialogResult=true;};p.Children.Add(t);p.Children.Add(b);Content=p;}}
