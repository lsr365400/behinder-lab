using System;
using System.Text;

public class A
{
    static int Gm(int a, int b) { int p = 0; for (int i = 0; i < 8; i++) { if ((b & 1) != 0) { p ^= a; } int hi = a & 0x80; a = (a << 1) & 0xFF; if (hi != 0) { a ^= 0x1b; } b = (b >> 1); } return p; }
    static int Rl(int v, int n) { return ((v << n) | (v >> (8 - n))) & 0xFF; }
    static int[] Sbx(bool inv)
    {
        int[] ex = new int[256]; int[] lg = new int[256]; int x = 1;
        for (int i = 0; i < 255; i++) { ex[i] = x; lg[x] = i; x = Gm(x, 3); }
        int[] sb = new int[256]; int[] isb = new int[256];
        for (int i = 0; i < 256; i++)
        {
            int s = (i == 0) ? 0 : ex[(255 - lg[i]) % 255];
            int v = s ^ Rl(s, 1) ^ Rl(s, 2) ^ Rl(s, 3) ^ Rl(s, 4) ^ 0x63;
            sb[i] = v; isb[v] = i;
        }
        return inv ? isb : sb;
    }
    static int[][] Kd(byte[] key)
    {
        int[] sb = Sbx(false);
        int[] rc = { 0x00, 0x01, 0x02, 0x04, 0x08, 0x10, 0x20, 0x40, 0x80, 0x1b, 0x36 };
        int[][] w = new int[44][];
        for (int i = 0; i < 4; i++) { w[i] = new int[] { key[4 * i] & 0xFF, key[4 * i + 1] & 0xFF, key[4 * i + 2] & 0xFF, key[4 * i + 3] & 0xFF }; }
        for (int i = 4; i < 44; i++)
        {
            int[] t = new int[] { w[i - 1][0], w[i - 1][1], w[i - 1][2], w[i - 1][3] };
            if (i % 4 == 0) { t = new int[] { t[1], t[2], t[3], t[0] }; for (int j = 0; j < 4; j++) { t[j] = sb[t[j]]; } t[0] ^= rc[i / 4]; }
            w[i] = new int[] { w[i - 4][0] ^ t[0], w[i - 4][1] ^ t[1], w[i - 4][2] ^ t[2], w[i - 4][3] ^ t[3] };
        }
        return w;
    }
    static void Ak(int[][] st, int[][] w, int rd) { for (int c = 0; c < 4; c++) { for (int r = 0; r < 4; r++) { st[r][c] ^= w[4 * rd + c][r]; } } }
    static void Sr(int[][] st) { for (int r = 1; r < 4; r++) { int[] t = new int[4]; for (int c = 0; c < 4; c++) { t[(c + r) % 4] = st[r][c]; } st[r] = t; } }
    static void Su(int[][] st, int[] isb) { for (int r = 0; r < 4; r++) { for (int c = 0; c < 4; c++) { st[r][c] = isb[st[r][c]]; } } }
    static void Mc(int[][] st) { for (int c = 0; c < 4; c++) { int a0 = st[0][c], a1 = st[1][c], a2 = st[2][c], a3 = st[3][c]; st[0][c] = Gm(a0, 14) ^ Gm(a1, 11) ^ Gm(a2, 13) ^ Gm(a3, 9); st[1][c] = Gm(a0, 9) ^ Gm(a1, 14) ^ Gm(a2, 11) ^ Gm(a3, 13); st[2][c] = Gm(a0, 13) ^ Gm(a1, 9) ^ Gm(a2, 14) ^ Gm(a3, 11); st[3][c] = Gm(a0, 11) ^ Gm(a1, 13) ^ Gm(a2, 9) ^ Gm(a3, 14); } }
    static byte[] Dblk(byte[] in16, int[][] w, int[] isb) { int[][] st = new int[4][]; for (int r = 0; r < 4; r++) st[r] = new int[4]; for (int c = 0; c < 4; c++) { for (int r = 0; r < 4; r++) { st[r][c] = in16[r + 4 * c] & 0xFF; } } Ak(st, w, 10); for (int rd = 9; rd >= 1; rd--) { Sr(st); Su(st, isb); Ak(st, w, rd); Mc(st); } Sr(st); Su(st, isb); Ak(st, w, 0); byte[] o = new byte[16]; for (int c = 0; c < 4; c++) { for (int r = 0; r < 4; r++) { o[r + 4 * c] = (byte)st[r][c]; } } return o; }
    static void SrF(int[][] st) { for (int r = 1; r < 4; r++) { int[] t = new int[4]; for (int c = 0; c < 4; c++) { t[c] = st[r][(c + r) % 4]; } st[r] = t; } }
    static void SuF(int[][] st) { int[] sb = Sbx(false); for (int r = 0; r < 4; r++) { for (int c = 0; c < 4; c++) { st[r][c] = sb[st[r][c]]; } } }
    static void McF(int[][] st) { for (int c = 0; c < 4; c++) { int a0 = st[0][c], a1 = st[1][c], a2 = st[2][c], a3 = st[3][c]; st[0][c] = Gm(a0, 2) ^ Gm(a1, 3) ^ a2 ^ a3; st[1][c] = a0 ^ Gm(a1, 2) ^ Gm(a2, 3) ^ a3; st[2][c] = a0 ^ a1 ^ Gm(a2, 2) ^ Gm(a3, 3); st[3][c] = Gm(a0, 3) ^ a1 ^ a2 ^ Gm(a3, 2); } }
    static byte[] Eblk(byte[] in16, int[][] w) { int[][] st = new int[4][]; for (int r = 0; r < 4; r++) st[r] = new int[4]; for (int c = 0; c < 4; c++) { for (int r = 0; r < 4; r++) { st[r][c] = in16[r + 4 * c] & 0xFF; } } Ak(st, w, 0); for (int rd = 1; rd <= 9; rd++) { SuF(st); SrF(st); McF(st); Ak(st, w, rd); } SuF(st); SrF(st); Ak(st, w, 10); byte[] o = new byte[16]; for (int c = 0; c < 4; c++) { for (int r = 0; r < 4; r++) { o[r + 4 * c] = (byte)st[r][c]; } } return o; }

    public static byte[] Dec(byte[] data, byte[] key)
    {
        int[][] w = Kd(key); int[] isb = Sbx(true);
        byte[] o = new byte[data.Length];
        for (int p = 0; p < data.Length; p += 16)
        {
            byte[] blk = new byte[16];
            for (int j = 0; j < 16; j++) blk[j] = data[p + j];
            byte[] dc = Dblk(blk, w, isb);
            for (int j = 0; j < 16; j++) o[p + j] = dc[j];
        }
        int pad = o[o.Length - 1] & 0xFF;
        if (pad >= 1 && pad <= 16) { byte[] o2 = new byte[o.Length - pad]; for (int j = 0; j < o2.Length; j++) o2[j] = o[j]; return o2; }
        return o;
    }
    public static byte[] Enc(byte[] data, byte[] key)
    {
        int pad = 16 - (data.Length % 16);
        byte[] p = new byte[data.Length + pad];
        for (int i = 0; i < data.Length; i++) p[i] = data[i];
        for (int i = 0; i < pad; i++) p[data.Length + i] = (byte)pad;
        int[][] w = Kd(key);
        byte[] o = new byte[p.Length];
        for (int b = 0; b < p.Length; b += 16)
        {
            byte[] blk = new byte[16];
            for (int j = 0; j < 16; j++) blk[j] = p[b + j];
            byte[] en = Eblk(blk, w);
            for (int j = 0; j < 16; j++) o[b + j] = en[j];
        }
        return o;
    }

    public static void Main(string[] args)
    {
        byte[] key = Encoding.UTF8.GetBytes("e45e329feb5d925b");
        byte[] pt = Encoding.UTF8.GetBytes(args.Length > 0 ? args[0] : "hello");
        byte[] ct = Enc(pt, key);
        StringBuilder sb = new StringBuilder();
        foreach (byte b in ct) sb.Append(b.ToString("x2"));
        Console.WriteLine("enc=" + sb.ToString());
        Console.WriteLine("dec=" + Encoding.UTF8.GetString(Dec(ct, key)));
    }
}
