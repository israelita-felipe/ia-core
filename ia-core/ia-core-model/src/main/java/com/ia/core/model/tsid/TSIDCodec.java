package com.ia.core.model.tsid;

import java.math.BigInteger;

/**
 * Codec for TSID encoding and decoding operations.
 * Handles Crockford's Base32 encoding, Base-N encoding, and custom formatting.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class TSIDCodec {

    private TSIDCodec() {
    }

    /** Crockford's Base32 alphabet uppercase */
    private static final char[] ALPHABET_UPPERCASE = {
        '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
        'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K',
        'M', 'N', 'P', 'Q', 'R', 'S', 'T', 'V', 'W', 'X', 'Y', 'Z'
    };

    /** Crockford's Base32 alphabet lowercase */
    private static final char[] ALPHABET_LOWERCASE = {
        '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
        'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'j', 'k',
        'm', 'n', 'p', 'q', 'r', 's', 't', 'v', 'w', 'x', 'y', 'z'
    };

    /** Alphabet values for decoding */
    private static final long[] ALPHABET_VALUES = initializeAlphabetValues();

    /** Base62 alphabet for encoding */
    private static final String BASE62_ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    /** Maximum value for base-n decoding overflow check */
    private static final BigInteger MAX_BASE_N_VALUE = BigInteger.valueOf(2).pow(64);

    /**
     * Initializes the alphabet values for Crockford's Base32 encoding.
     * Maps each valid character to its numeric value (-1 for invalid chars).
     *
     * @return array of alphabet values indexed by character code
     */
    private static long[] initializeAlphabetValues() {
        final long[] values = new long[128];
        for (int i = 0; i < values.length; i++) {
            values[i] = -1;
        }
        // Numbers
        values['0'] = 0x00;
        values['1'] = 0x01;
        values['2'] = 0x02;
        values['3'] = 0x03;
        values['4'] = 0x04;
        values['5'] = 0x05;
        values['6'] = 0x06;
        values['7'] = 0x07;
        values['8'] = 0x08;
        values['9'] = 0x09;
        // Lower case
        values['a'] = 0x0a;
        values['b'] = 0x0b;
        values['c'] = 0x0c;
        values['d'] = 0x0d;
        values['e'] = 0x0e;
        values['f'] = 0x0f;
        values['g'] = 0x10;
        values['h'] = 0x11;
        values['j'] = 0x12;
        values['k'] = 0x13;
        values['m'] = 0x14;
        values['n'] = 0x15;
        values['p'] = 0x16;
        values['q'] = 0x17;
        values['r'] = 0x18;
        values['s'] = 0x19;
        values['t'] = 0x1a;
        values['v'] = 0x1b;
        values['w'] = 0x1c;
        values['x'] = 0x1d;
        values['y'] = 0x1e;
        values['z'] = 0x1f;
        // Lower case OIL (ambiguous characters)
        values['o'] = 0x00;
        values['i'] = 0x01;
        values['l'] = 0x01;
        // Upper case
        values['A'] = 0x0a;
        values['B'] = 0x0b;
        values['C'] = 0x0c;
        values['D'] = 0x0d;
        values['E'] = 0x0e;
        values['F'] = 0x0f;
        values['G'] = 0x10;
        values['H'] = 0x11;
        values['J'] = 0x12;
        values['K'] = 0x13;
        values['M'] = 0x14;
        values['N'] = 0x15;
        values['P'] = 0x16;
        values['Q'] = 0x17;
        values['R'] = 0x18;
        values['S'] = 0x19;
        values['T'] = 0x1a;
        values['V'] = 0x1b;
        values['W'] = 0x1c;
        values['X'] = 0x1d;
        values['Y'] = 0x1e;
        values['Z'] = 0x1f;
        // Upper case OIL (ambiguous characters)
        values['O'] = 0x00;
        values['I'] = 0x01;
        values['L'] = 0x01;
        return values;
    }

    /**
     * Encodes a TSID number to Crockford's Base32 string (13 characters).
     *
     * @param number the TSID number
     * @param uppercase true for uppercase, false for lowercase
     * @return canonical TSID string
     */
    public static String toCanonicalString(final long number, final boolean uppercase) {
        final char[] alphabet = uppercase ? ALPHABET_UPPERCASE : ALPHABET_LOWERCASE;
        final char[] chars = new char[13];

        chars[0x00] = alphabet[(int) ((number >>> 60) & 0b11111)];
        chars[0x01] = alphabet[(int) ((number >>> 55) & 0b11111)];
        chars[0x02] = alphabet[(int) ((number >>> 50) & 0b11111)];
        chars[0x03] = alphabet[(int) ((number >>> 45) & 0b11111)];
        chars[0x04] = alphabet[(int) ((number >>> 40) & 0b11111)];
        chars[0x05] = alphabet[(int) ((number >>> 35) & 0b11111)];
        chars[0x06] = alphabet[(int) ((number >>> 30) & 0b11111)];
        chars[0x07] = alphabet[(int) ((number >>> 25) & 0b11111)];
        chars[0x08] = alphabet[(int) ((number >>> 20) & 0b11111)];
        chars[0x09] = alphabet[(int) ((number >>> 15) & 0b11111)];
        chars[0x0a] = alphabet[(int) ((number >>> 10) & 0b11111)];
        chars[0x0b] = alphabet[(int) ((number >>> 5) & 0b11111)];
        chars[0x0c] = alphabet[(int) (number & 0b11111)];

        return new String(chars);
    }

    /**
     * Parses a canonical TSID string to a number.
     *
     * @param string the canonical string
     * @return the TSID number
     * @throws IllegalArgumentException if string is invalid
     */
    public static long parseCanonicalString(final String string) {
        final char[] chars = toCharArray(string);
        long number = 0;

        number |= ALPHABET_VALUES[chars[0x00]] << 60;
        number |= ALPHABET_VALUES[chars[0x01]] << 55;
        number |= ALPHABET_VALUES[chars[0x02]] << 50;
        number |= ALPHABET_VALUES[chars[0x03]] << 45;
        number |= ALPHABET_VALUES[chars[0x04]] << 40;
        number |= ALPHABET_VALUES[chars[0x05]] << 35;
        number |= ALPHABET_VALUES[chars[0x06]] << 30;
        number |= ALPHABET_VALUES[chars[0x07]] << 25;
        number |= ALPHABET_VALUES[chars[0x08]] << 20;
        number |= ALPHABET_VALUES[chars[0x09]] << 15;
        number |= ALPHABET_VALUES[chars[0x0a]] << 10;
        number |= ALPHABET_VALUES[chars[0x0b]] << 5;
        number |= ALPHABET_VALUES[chars[0x0c]];

        return number;
    }

    /**
     * Encodes a TSID to a base-n string.
     *
     * @param number the TSID number
     * @param base the radix (2-62)
     * @return base-n encoded string
     * @throws IllegalArgumentException if base is invalid
     */
    public static String encodeBaseN(final long number, final int base) {
        if (base < 2 || base > 62) {
            throw new IllegalArgumentException(String.format("Invalid base: %s", base));
        }
        BigInteger x = new BigInteger(1, toBytes(number));
        final BigInteger radix = BigInteger.valueOf(base);
        final int length = (int) Math.ceil(Long.SIZE / (Math.log(base) / Math.log(2)));
        int b = length;
        char[] buffer = new char[length];
        while (x.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] result = x.divideAndRemainder(radix);
            buffer[--b] = BASE62_ALPHABET.charAt(result[1].intValue());
            x = result[0];
        }
        while (b > 0) {
            buffer[--b] = '0';
        }
        return new String(buffer);
    }

    /**
     * Decodes a base-n string to a TSID number.
     *
     * @param string the base-n string
     * @param base the radix (2-62)
     * @return the TSID number
     * @throws IllegalArgumentException if string or base is invalid
     */
    public static long decodeBaseN(final String string, final int base) {
        if (base < 2 || base > 62) {
            throw new IllegalArgumentException(String.format("Invalid base: %s", base));
        }
        BigInteger x = BigInteger.ZERO;
        final BigInteger radix = BigInteger.valueOf(base);
        final int length = (int) Math.ceil(Long.SIZE / (Math.log(base) / Math.log(2)));
        if (string == null) {
            throw new IllegalArgumentException(String.format("Invalid base-%d string: null", base));
        }
        if (string.length() != length) {
            throw new IllegalArgumentException(String.format("Invalid base-%d length: %s", base, string.length()));
        }
        for (int i = 0; i < string.length(); i++) {
            final long plus = BASE62_ALPHABET.indexOf(string.charAt(i));
            if (plus < 0 || plus >= base) {
                throw new IllegalArgumentException(String.format("Invalid base-%d character: %s", base, string.charAt(i)));
            }
            x = x.multiply(radix).add(BigInteger.valueOf(plus));
        }
        if (x.compareTo(MAX_BASE_N_VALUE) > 0) {
            throw new IllegalArgumentException(String.format("Invalid base-%d value (overflow): %s", base, x));
        }
        return x.longValue();
    }

    /**
     * Formats a TSID number using a custom format string.
     *
     * @param number the TSID number
     * @param format the format string with placeholders
     * @return formatted string
     * @throws IllegalArgumentException if format is invalid
     */
    public static String format(final long number, final String format) {
        if (format == null) {
            throw new IllegalArgumentException(String.format("Invalid format string: \"%s\"", format));
        }
        final int i = format.indexOf("%");
        if (i < 0 || i == format.length() - 1) {
            throw new IllegalArgumentException(String.format("Invalid format string: \"%s\"", format));
        }
        final String head = format.substring(0, i);
        final String tail = format.substring(i + 2);
        final char placeholder = format.charAt(i + 1);
        switch (placeholder) {
            case 'S':
                return head + toCanonicalString(number, true) + tail;
            case 's':
                return head + toCanonicalString(number, false) + tail;
            case 'X':
                return head + encodeBaseN(number, 16) + tail;
            case 'x':
                return head + encodeBaseN(number, 16).toLowerCase() + tail;
            case 'd':
                return head + encodeBaseN(number, 10) + tail;
            case 'z':
                return head + encodeBaseN(number, 62) + tail;
            default:
                throw new IllegalArgumentException(String.format("Invalid placeholder: \"%%%s\"", placeholder));
        }
    }

    /**
     * Parses a formatted string back to a TSID number.
     *
     * @param formatted the formatted string
     * @param format the format string
     * @return the TSID number
     * @throws IllegalArgumentException if input is invalid
     */
    public static long unformat(final String formatted, final String format) {
        if (formatted == null || format == null) {
            throw new IllegalArgumentException(String.format("Invalid formatted string: \"%s\"", formatted));
        }
        final int i = format.indexOf("%");
        if (i < 0 || i == format.length() - 1) {
            throw new IllegalArgumentException(String.format("Invalid format string: \"%s\"", format));
        }
        final String head = format.substring(0, i);
        final String tail = format.substring(i + 2);
        final char placeholder = format.charAt(i + 1);
        final int length = formatted.length() - head.length() - tail.length();
        if (!formatted.startsWith(head) || !formatted.endsWith(tail)) {
            throw new IllegalArgumentException(String.format("Invalid formatted string: \"%s\"", formatted));
        }
        final String substring = formatted.substring(i, i + length);
        switch (placeholder) {
            case 'S':
            case 's':
                return parseCanonicalString(substring);
            case 'X':
            case 'x':
                return decodeBaseN(substring.toUpperCase(), 16);
            case 'd':
                return decodeBaseN(substring, 10);
            case 'z':
                return decodeBaseN(substring, 62);
            default:
                throw new IllegalArgumentException(String.format("Invalid placeholder: \"%%%s\"", placeholder));
        }
    }

    /**
     * Validates a character array for canonical TSID format.
     *
     * @param chars the character array
     * @return true if valid
     */
    public static boolean isValidCharArray(final char[] chars) {
        if (chars == null || chars.length != 13) {
            return false;
        }
        if ((ALPHABET_VALUES[chars[0]] & 0b10000) != 0) {
            return false;
        }
        for (char c : chars) {
            if (ALPHABET_VALUES[c] == -1) {
                return false;
            }
        }
        return true;
    }

    /**
     * Converts a string to char array with validation.
     *
     * @param string the string
     * @return char array
     * @throws IllegalArgumentException if string is invalid
     */
    public static char[] toCharArray(final String string) {
        char[] chars = string == null ? null : string.toCharArray();
        if (!isValidCharArray(chars)) {
            throw new IllegalArgumentException(String.format("Invalid TSID string: \"%s\"", string));
        }
        return chars;
    }

    /**
     * Converts a TSID number to byte array (big-endian).
     *
     * @param number the TSID number
     * @return 8-byte array
     */
    public static byte[] toBytes(final long number) {
        final byte[] bytes = new byte[8];
        bytes[0x0] = (byte) (number >>> 56);
        bytes[0x1] = (byte) (number >>> 48);
        bytes[0x2] = (byte) (number >>> 40);
        bytes[0x3] = (byte) (number >>> 32);
        bytes[0x4] = (byte) (number >>> 24);
        bytes[0x5] = (byte) (number >>> 16);
        bytes[0x6] = (byte) (number >>> 8);
        bytes[0x7] = (byte) (number);
        return bytes;
    }

    /**
     * Converts a byte array to TSID number.
     *
     * @param bytes 8-byte array
     * @return the TSID number
     * @throws IllegalArgumentException if bytes is null or not 8 bytes
     */
    public static long fromBytes(final byte[] bytes) {
        if (bytes == null || bytes.length != 8) {
            throw new IllegalArgumentException("Invalid TSID bytes");
        }
        long number = 0;
        number |= (bytes[0x0] & 0xffL) << 56;
        number |= (bytes[0x1] & 0xffL) << 48;
        number |= (bytes[0x2] & 0xffL) << 40;
        number |= (bytes[0x3] & 0xffL) << 32;
        number |= (bytes[0x4] & 0xffL) << 24;
        number |= (bytes[0x5] & 0xffL) << 16;
        number |= (bytes[0x6] & 0xffL) << 8;
        number |= (bytes[0x7] & 0xffL);
        return number;
    }
}