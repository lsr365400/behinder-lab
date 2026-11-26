<?php
// 浏览器拟真头库——来源：宿主 Edge 157 真实访问捕获（2026-11-19，见 免杀记录\流量层\真实浏览器头样本\capture_raw.txt）
// 头序与值均为实测；XHR 组含 Origin/Referer（同源 fetch POST 形态）
// 2026-11-23 修正：Origin 插入位置（应在 Sec-Fetch-Site 之前）；nav 组补 sec-ch-ua-mobile 并对齐实测顺序；
//                 Referer 改为可选参数（默认站点根，不再虚构 /admin/index.php）

function bh_edge_ua() {
    return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0";
}
function bh_chrome_ua() {
    // Chrome 无 Edge 标记形态（同内核版本，常见组合）——非实测，标注为衍生
    return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36";
}
function bh_chua_edge() {
    return '"Not-A.Brand";v="99", "Microsoft Edge";v="157", "Chromium";v="157"';
}
function bh_chua_chrome() {
    return '"Chromium";v="157", "Not-A.Brand";v="99", "Google Chrome";v="157"';
}

// $mode: "xhr"（fetch POST，用于命令传输）/ "nav"（页面导航 GET，用于 Referer 前置请求）
// $url:  目标 URL（生成同源 Origin）
// $ct:   Content-Type（xhr 模式）
// $ref:  Referer（可选；默认站点根。前置 GET 后应传实际访问过的页面）
function browser_headers($mode = "xhr", $url = null, $ct = null, $ref = null) {
    $u = parse_url($url ?: "");
    $origin = isset($u['scheme']) ? $u['scheme'] . "://" . $u['host'] . (isset($u['port']) ? ":" . $u['port'] : "") : "";
    if ($ref === null) { $ref = $origin . "/"; }
    $ua = bh_edge_ua(); $chua = bh_chua_edge();
    if ($mode === "nav") {
        // 实测顺序：sec-ch-ua → sec-ch-ua-mobile → sec-ch-ua-platform → Upgrade → UA → Accept → Sec-Fetch → Accept-Encoding/Language
        return array(
            "Connection: keep-alive",
            "sec-ch-ua: " . $chua,
            "sec-ch-ua-mobile: ?0",
            "sec-ch-ua-platform: \"Windows\"",
            "Upgrade-Insecure-Requests: 1",
            "User-Agent: " . $ua,
            "Accept: text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7",
            "Sec-Fetch-Site: none",
            "Sec-Fetch-Mode: navigate",
            "Sec-Fetch-User: ?1",
            "Sec-Fetch-Dest: document",
            "Accept-Encoding: gzip, deflate, br, zstd",
            "Accept-Language: zh-CN,zh;q=0.9,en;q=0.8,en-GB;q=0.7,en-US;q=0.6",
        );
    }
    // xhr（fetch POST 同源）——实测头序：Origin 位于 Sec-Fetch-Site 之前
    $h = array(
        "Connection: keep-alive",
        "sec-ch-ua-platform: \"Windows\"",
        "User-Agent: " . $ua,
        "sec-ch-ua: " . $chua,
        "Content-Type: " . ($ct ?: "application/x-www-form-urlencoded; charset=UTF-8"),
        "sec-ch-ua-mobile: ?0",
        "Accept: */*",
        "Sec-Fetch-Site: same-origin",
        "Sec-Fetch-Mode: cors",
        "Sec-Fetch-Dest: empty",
        "Referer: " . $ref,
        "Accept-Encoding: gzip, deflate, br, zstd",
        "Accept-Language: zh-CN,zh;q=0.9,en;q=0.8,en-GB;q=0.7,en-US;q=0.6",
    );
    if ($origin) { array_splice($h, 7, 0, array("Origin: " . $origin)); }  // 插在 Sec-Fetch-Site 之前（真实 Edge 实测位置）
    return $h;
}
