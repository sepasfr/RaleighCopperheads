import java.io.*;
import java.math.BigInteger;

public class Main {

    // ----- Memory-optimized token reader -----
    static final class FastScanner {
        private final InputStream in;
        private final byte[] buf = new byte[8192];  // Reduced from 64KB to 8KB
        private int p = 0, n = 0;
        private final StringBuilder sb = new StringBuilder(32); // Reusable StringBuilder

        FastScanner(InputStream in) { this.in = in; }

        private int read() throws IOException {
            if (p >= n) { n = in.read(buf); p = 0; if (n <= 0) return -1; }
            return buf[p++];
        }

        String next() throws IOException {
            int c;
            do { c = read(); } while (c <= 32);
            sb.setLength(0); // Reuse StringBuilder
            while (c > 32) { sb.append((char)c); c = read(); }
            return sb.toString();
        }

        int nextInt() throws IOException { return Integer.parseInt(next()); }
    }

    // Reusable BigInteger constants to reduce allocations
    private static final BigInteger TWO = BigInteger.valueOf(2);
    private static final BigInteger FOUR = BigInteger.valueOf(4);
    private static final BigInteger NINETEEN = BigInteger.valueOf(19);

    // Round-half-even of num/den (den>0)
    static BigInteger roundHalfEven(BigInteger num, BigInteger den) {
        BigInteger[] qr = num.divideAndRemainder(den);
        BigInteger q = qr[0], r = qr[1];
        int cmp = r.shiftLeft(1).compareTo(den);
        if (cmp < 0) return q;                    // < 1/2
        if (cmp > 0) return q.add(BigInteger.ONE); // > 1/2
        // exact half: tie -> to even
        return q.testBit(0) ? q.add(BigInteger.ONE) : q;
    }

    // Compute (aN, bN) using O(1) memory
    static BigInteger[] ab(int N) {
        if (N <= 1) return new BigInteger[]{BigInteger.ONE, BigInteger.ONE};
        BigInteger a0 = BigInteger.ONE, a1 = BigInteger.ONE;
        BigInteger b0 = BigInteger.ONE, b1 = BigInteger.ONE;
        for (int i = 2; i <= N; i++) {
            BigInteger an = a1.add(a0.shiftLeft(1));   // a_n = a_{n-1} + 2 a_{n-2}
            BigInteger bn = b1.add(b0.shiftLeft(2));   // b_n = b_{n-1} + 4 b_{n-2}
            a0 = a1; a1 = an;
            b0 = b1; b1 = bn;
        }
        return new BigInteger[]{a1, b1};
    }

    public static void main(String[] args) throws Exception {
        FastScanner fs = new FastScanner(System.in);
        // Reduced output buffer from 8KB to 4KB
        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(System.out), 4096);

        int T = Integer.parseInt(fs.next());

        for (int tc = 0; tc < T; tc++) {
            BigInteger S = new BigInteger(fs.next());  // up to ~1e20 or more
            int N = Integer.parseInt(fs.next());

            BigInteger[] ab = ab(N);
            BigInteger aN = ab[0], bN = ab[1];

            // Exact reduction to keep numbers tiny:
            // want round( 19 * S * bN / (aN^2) ).
            // First cancel one factor of aN with bN if possible.
            BigInteger g = aN.gcd(bN);
            bN = bN.divide(g);
            BigInteger aQuot = aN.divide(g);           // so denom is aN * aQuot (== aN^2 / g)

            // Combine remaining denominator and cancel with S and 19 before multiplying.
            BigInteger den = aN.multiply(aQuot);

            BigInteger gS = den.gcd(S);
            if (!gS.equals(BigInteger.ONE)) {
                den = den.divide(gS);
                S = S.divide(gS);
            }

            if (!den.mod(NINETEEN).equals(BigInteger.ZERO)) {
                // 19 stays in numerator
                BigInteger num = bN.multiply(S).multiply(NINETEEN);
                out.write(roundHalfEven(num, den).toString());
            } else {
                // cancel 19 from denominator
                den = den.divide(NINETEEN);
                BigInteger num = bN.multiply(S);
                out.write(roundHalfEven(num, den).toString());
            }
            out.newLine();
        }

        out.flush();
    }
}
