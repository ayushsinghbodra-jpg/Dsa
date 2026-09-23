/*
 * Learning perspective for FastFourierTransform
 *
 * 1. Core idea:
 *    The FFT evaluates a polynomial at the n-th complex roots of unity in O(N log N), then an inverse FFT
 *    (with a negated angle and a final 1/n scaling) converts samples back to coefficients. That makes
 *    polynomial multiplication trivial: evaluate both inputs at the roots of unity, multiply the values
 *    pointwise, and run the inverse transform on the product. The Complex class here implements add/sub/mul
 *    over real/imaginary parts; the core fft(a, invert) is the iterative Cooley-Tukey algorithm that first
 *    reorders the array with a bit-reversal permutation, then performs log N "butterfly" stages where each
 *    pair a[i], a[i + len/2] is blended with a running root of unity w (twiddle factor).
 *
 * 2. Why it matters:
 *    - The naive convolution of two degree-N polynomials is O(N^2); the FFT route is O(N log N), which is why
 *      signal processing, big-integer multiplication (via convolution), and many contest problems all rest on it.
 *    - The same transform is the backbone of spectral analysis in audio, image (filter) processing, and deep
 *      learning convolution accelerators.
 *
 * 3. How the code runs (follow multiplyPolynomials in main):
 *    - main multiplies A(x) = 1 + 2x + 3x^2 by B(x) = 4 + 5x + 6x^2.
 *    - multiplyPolynomials pads to the next power of two at least len(A) + len(B) - 1 = 5, so n = 8; both arrays
 *      are copied into Complex arrays fa[] and fb[] (missing slots become 0).
 *    - Forward FFT on both fa and fb:
 *        * fft(a, false) first does the bit-reversal permutation so each element lands in butterfly-ready order.
 *        * Then, for len = 2, 4, 8, it computes wlen = e^{+-2*pi*i/len}, and for every block of len it loops j over
 *          the top half, letting v = a[i+j+len/2] * w, u = a[i+j]; the butterfly overwrites a[i+j] = u + v and
 *          a[i+j+len/2] = u - v, then advances w by wlen.
 *        * After all stages fa[] holds A evaluated at the 8 roots, fb[] holds B's evaluations.
 *    - Pointwise product: fa[i] = fa[i].mul(fb[i]) in O(n).
 *    - Inverse FFT: fft(fa, true) (angles negated, values divided by n afterward), and the first `needed = 5`
 *      coefficients are rounded to longs: [4, 13, 28, 27, 18], matching the expected product.
 *
 * 4. Time & space complexity:
 *    - O(N log N) for each FFT; time is O(N log N) overall (three transforms + O(N) pointwise). Space is O(N).
 */

import java.util.Arrays;

/**
 * Fast Fourier Transform (FFT) & Fast Polynomial Multiplication in O(N log N).
 *
 * <h2>Core Concept & Invariant</h2>
 * The Fast Fourier Transform (Cooley-Tukey algorithm) converts a polynomial of degree $N$
 * from coefficient form to point-value form at the $N$-th complex roots of unity:
 * <pre>
 *   \omega_N^k = e^{2\pi i k / N} = \cos\left(\frac{2\pi k}{N}\right) + i \sin\left(\frac{2\pi k}{N}\right)
 * </pre>
 *
 * <h3>Polynomial Convolution:</h3>
 * <ol>
 *   <li>Pad polynomials $A(x)$ and $B(x)$ to power-of-two length $N \ge \text{deg}(A) + \text{deg}(B) + 1$.</li>
 *   <li>Compute point-value evaluations via Forward FFT: $\hat{A} = \text{FFT}(A)$, $\hat{B} = \text{FFT}(B)$.</li>
 *   <li>Pointwise multiply: $\hat{C}[k] = \hat{A}[k] \times \hat{B}[k]$ in $\Theta(N)$ time.</li>
 *   <li>Inverse FFT (IFFT) converts $\hat{C}$ back to coefficient form $C(x)$.</li>
 * </ol>
 *
 * <h2>Complexity:</h2>
 * <ul>
 *   <li><b>Time Complexity:</b> &Theta;(N log N) using iterative bit-reversal FFT.</li>
 *   <li><b>Space Complexity:</b> &Theta;(N).</li>
 * </ul>
 */
public class FastFourierTransform {

    public static class Complex {
        public double re, im;
        public Complex(double re, double im) { this.re = re; this.im = im; }

        public Complex add(Complex b) { return new Complex(this.re + b.re, this.im + b.im); }
        public Complex sub(Complex b) { return new Complex(this.re - b.re, this.im - b.im); }
        public Complex mul(Complex b) {
            return new Complex(this.re * b.re - this.im * b.im, this.re * b.im + this.im * b.re);
        }
    }

    /** In-place iterative Cooley-Tukey FFT / IFFT with bit-reversal permutation. */
    public static void fft(Complex[] a, boolean invert) {
        int n = a.length;

        // Bit-reversal permutation
        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;
            for (; (j & bit) != 0; bit >>= 1) {
                j ^= bit;
            }
            j ^= bit;
            if (i < j) {
                Complex temp = a[i];
                a[i] = a[j];
                a[j] = temp;
            }
        }

        // Butterfly operations
        for (int len = 2; len <= n; len <<= 1) {
            double ang = 2 * Math.PI / len * (invert ? -1 : 1);
            Complex wlen = new Complex(Math.cos(ang), Math.sin(ang));

            for (int i = 0; i < n; i += len) {
                Complex w = new Complex(1, 0);
                for (int j = 0; j < len / 2; j++) {
                    Complex u = a[i + j];
                    Complex v = a[i + j + len / 2].mul(w);
                    a[i + j] = u.add(v);
                    a[i + j + len / 2] = u.sub(v);
                    w = w.mul(wlen);
                }
            }
        }

        if (invert) {
            for (int i = 0; i < n; i++) {
                a[i].re /= n;
                a[i].im /= n;
            }
        }
    }

    /** Multiplies two integer polynomials in O(N log N). */
    public static long[] multiplyPolynomials(long[] polyA, long[] polyB) {
        int n = 1;
        int needed = polyA.length + polyB.length - 1;
        while (n < needed) n <<= 1;

        Complex[] fa = new Complex[n];
        Complex[] fb = new Complex[n];

        for (int i = 0; i < n; i++) {
            fa[i] = new Complex(i < polyA.length ? polyA[i] : 0, 0);
            fb[i] = new Complex(i < polyB.length ? polyB[i] : 0, 0);
        }

        fft(fa, false);
        fft(fb, false);

        for (int i = 0; i < n; i++) {
            fa[i] = fa[i].mul(fb[i]);
        }

        fft(fa, true);

        long[] result = new long[needed];
        for (int i = 0; i < needed; i++) {
            result[i] = Math.round(fa[i].re);
        }

        return result;
    }

    public static void main(String[] args) {
        System.out.println("=== Fast Fourier Transform (FFT) Demonstration ===");

        // Polynomial A(x) = 1 + 2x + 3x^2
        // Polynomial B(x) = 4 + 5x + 6x^2
        // Product C(x) = 4 + 13x + 28x^2 + 27x^3 + 18x^4
        long[] A = {1, 2, 3};
        long[] B = {4, 5, 6};

        long[] C = multiplyPolynomials(A, B);
        System.out.println("Polynomial A coefficients: " + Arrays.toString(A));
        System.out.println("Polynomial B coefficients: " + Arrays.toString(B));
        System.out.println("Product C coefficients:    " + Arrays.toString(C) + " (Expected: [4, 13, 28, 27, 18])");
    }
}
