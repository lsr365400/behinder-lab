#!/usr/bin/perl
# 把生成的 JSP 免杀马抽取为可编译的 Java 检查文件（声明块 + 脚本体分别嵌入桩类）
use strict; use warnings;
my ($jsp, $out) = @ARGV;
open my $fh, '<', $jsp or die "open $jsp: $!"; binmode $fh;
my $s = do { local $/; <$fh> }; close $fh;
$s =~ s/<%@.*?%>//gs;
my ($decl) = $s =~ /<%!(.*?)%>/gs;
$s =~ s/<%!.*?%>//gs;
my ($body) = $s =~ /<%(.*?)%>/gs;
die "extract failed: decl=" . (defined $decl ? 'ok' : 'undef') . " body=" . (defined $body ? 'ok' : 'undef') . "\n" unless defined $decl && defined $body;
my $tpl = <<'EOT';
import javax.crypto.*; import javax.crypto.spec.*; import java.io.*; import java.util.*;
public class JspCheck {
    static class Req { public String getMethod(){ return "POST"; } public java.io.BufferedReader getReader(){ return null; } }
    static class Sess { public void putValue(String a, String b){ } }
    Req request = new Req(); Sess session = new Sess(); Object pageContext = new Object();
__DECL__
    void run() throws Exception {
__BODY__
    }
}
EOT
$tpl =~ s/__DECL__/$decl/;
$tpl =~ s/__BODY__/$body/;
open my $o, '>', $out or die "write $out: $!"; binmode $o; print $o $tpl; close $o;
print "extracted -> $out\n";
