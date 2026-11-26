<?php
/**
 * 河马在线查杀（n.shellpub.com）自动化上传/查询工具
 *
 * 用法：
 *   php shellpub_check.php <zip文件路径> [等待秒数，默认60]
 *
 * 流程：POST /api/v1/zip (multipart userfile) → tid
 *       → 轮询 GET /api/v1/resultpage?tid=<tid> 直到 stage=Finished
 *       → GET /zip/tid/<tid>.html 解析检出结果
 *
 * ⚠️ OPSEC：上传的样本会被河马服务器留存并进入其特征库。
 *    只上传"一次性变体"（每次生成的新样本），严禁上传核心模板。
 */
if ($argc < 2) {
    fwrite(STDERR, "用法: php shellpub_check.php <zip文件> [等待秒数=60]\n");
    exit(1);
}
$zipPath = $argv[1];
$waitSec = isset($argv[2]) ? (int)$argv[2] : 60;
if (!is_file($zipPath)) { fwrite(STDERR, "zip 不存在: $zipPath\n"); exit(1); }

$base = 'https://n.shellpub.com';
$ch = curl_init();
curl_setopt_array($ch, array(
    CURLOPT_RETURNTRANSFER => true,
    CURLOPT_TIMEOUT => 60,
    CURLOPT_SSL_VERIFYPEER => false,
));
// 1. 上传
curl_setopt($ch, CURLOPT_URL, $base . '/api/v1/zip');
curl_setopt($ch, CURLOPT_POST, true);
curl_setopt($ch, CURLOPT_POSTFIELDS, array('userfile' => new CURLFile($zipPath, 'application/zip', basename($zipPath))));
$resp = curl_exec($ch);
if ($resp === false) { fwrite(STDERR, '上传失败: ' . curl_error($ch) . "\n"); exit(1); }
$j = json_decode($resp, true);
if (!isset($j['data']['tid'])) { fwrite(STDERR, "上传响应异常: $resp\n"); exit(1); }
$tid = $j['data']['tid'];
echo "[UPLOAD] OK tid=$tid md5=" . (isset($j['data']['md5']) ? $j['data']['md5'] : '?') . "\n";

// 2. 轮询结果（stage=Finished）
$stage = '';
$deadline = time() + max($waitSec, 15);
while (time() < $deadline) {
    sleep(5);
    curl_setopt($ch, CURLOPT_HTTPGET, true);
    curl_setopt($ch, CURLOPT_POSTFIELDS, null);
    curl_setopt($ch, CURLOPT_URL, $base . '/api/v1/resultpage?tid=' . urlencode($tid));
    $r = curl_exec($ch);
    $jj = json_decode($r, true);
    if (isset($jj['data']['stage'])) {
        $stage = $jj['data']['stage'];
        $prog = isset($jj['data']['progress']) ? $jj['data']['progress'] : '?';
        echo "[POLL] stage=$stage progress=$prog\n";
        if ($stage === 'Finished' || $stage === 'Failed') break;
    }
}
if ($stage !== 'Finished') { echo "[WARN] 扫描未完成（stage=$stage），稍后可手动查: {$base}/resultpage?tid=$tid\n"; exit(0); }

// 3. 拉报告并解析
curl_setopt($ch, CURLOPT_URL, $base . '/zip/tid/' . $tid . '.html');
curl_setopt($ch, CURLOPT_HTTPGET, true);
curl_setopt($ch, CURLOPT_POSTFIELDS, null);
$html = curl_exec($ch);
curl_close($ch);
preg_match('/"counts":\{"bc":(\d+),"ac":(\d+)\}/', $html, $cm);
preg_match('/"results":\[(.*?)\],"engine_version"/s', $html, $rm);
echo "=== 检测报告 ===\n";
echo '后门/疑似/总数: ' . (isset($cm[1]) ? "{$cm[1]}/{$cm[2]}" : '?') . "\n";
if (isset($rm[1])) {
    foreach (json_decode('[' . $rm[1] . ']', true) as $row) {
        echo '- ' . $row['filename'] . ' | ' . $row['type'] . ' | ' . $row['description']
           . ' | ' . (isset($row['rule_id']) ? $row['rule_id'] : '?')
           . ' | md5=' . $row['md5'] . "\n";
    }
} else {
    echo "(无检出条目)\n";
}
echo "报告页: {$base}/zip/tid/{$tid}.html\n";
