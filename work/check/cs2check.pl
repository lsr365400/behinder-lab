#!/usr/bin/perl
# 把生成的 ASPX 免杀马抽取为可编译的 C# 检查文件（script 块方法 + 页面代码嵌入 Page 桩类）
use strict; use warnings;
my ($aspx, $out) = @ARGV;
open my $fh, '<', $aspx or die "open $aspx: $!"; binmode $fh;
my $s = do { local $/; <$fh> }; close $fh;
$s =~ s/<%@.*?%>//gs;
my ($junk) = $s =~ /<script runat="server">(.*?)<\/script>/gs;
$s =~ s/<script runat="server">.*?<\/script>//gs;
my ($body) = $s =~ /<%(.*?)%>/gs;
die "extract failed: body=" . (defined $body ? 'ok' : 'undef') . "\n" unless defined $body;
$junk = defined $junk ? $junk : '';
my $tpl = <<'EOT';
using System; using System.Text; using System.Reflection; using System.Web; using System.Web.SessionState; using System.Security.Cryptography;
public class AspxCheck : System.Web.UI.Page {
__JUNK__
    protected void Body() {
__BODY__
    }
}
EOT
$tpl =~ s/__JUNK__/$junk/;
$tpl =~ s/__BODY__/$body/;
open my $o, '>', $out or die "write $out: $!"; binmode $o; print $o $tpl; close $o;
print "extracted -> $out\n";
