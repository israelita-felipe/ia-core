package com.ia.core.model.tsid;

/**
 * Random generator abstraction for TSID generation.
 * Supports both byte-based and int-based random sources.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface TSIDRandom {
    int nextInt();
    byte[] nextBytes(int length);

    static TSIDRandom secure() {
        return new ByteRandom(new java.security.SecureRandom());
    }

    static TSIDRandom pseudoRandom() {
        return new IntRandom(java.util.concurrent.ThreadLocalRandom.current()::nextInt);
    }

    static TSIDRandom of(java.util.Random random) {
        if (random instanceof java.security.SecureRandom) {
            return new ByteRandom((java.security.SecureRandom) random);
        }
        return new IntRandom(random);
    }

    static TSIDRandom of(java.util.function.IntSupplier supplier) {
        return new IntRandom(supplier);
    }

    static TSIDRandom of(java.util.function.IntFunction<byte[]> function) {
        return new ByteRandom(function);
    }

    /**
     * Int-based random implementation.
     */
    final class IntRandom implements TSIDRandom {
        private final java.util.function.IntSupplier supplier;

        IntRandom(java.util.Random random) {
            this(random != null ? random::nextInt : java.util.concurrent.ThreadLocalRandom.current()::nextInt);
        }

        IntRandom(java.util.function.IntSupplier supplier) {
            this.supplier = supplier;
        }

        @Override
        public int nextInt() {
            return supplier.getAsInt();
        }

        @Override
        public byte[] nextBytes(int length) {
            int shift = 0;
            long random = 0;
            final byte[] bytes = new byte[length];
            for (int i = 0; i < length; i++) {
                if (shift < Byte.SIZE) {
                    shift = Integer.SIZE;
                    random = supplier.getAsInt();
                }
                shift -= Byte.SIZE;
                bytes[i] = (byte) (random >>> shift);
            }
            return bytes;
        }
    }

    /**
     * Byte-based random implementation.
     */
    final class ByteRandom implements TSIDRandom {
        private final java.util.function.IntFunction<byte[]> function;

        ByteRandom(java.security.SecureRandom random) {
            this(random != null ? length -> {
                byte[] bytes = new byte[length];
                random.nextBytes(bytes);
                return bytes;
            } : length -> {
                byte[] bytes = new byte[length];
                new java.security.SecureRandom().nextBytes(bytes);
                return bytes;
            });
        }

        ByteRandom(java.util.function.IntFunction<byte[]> function) {
            this.function = function;
        }

        @Override
        public int nextInt() {
            byte[] bytes = function.apply(Integer.BYTES);
            int number = 0;
            for (byte b : bytes) {
                number = (number << 8) | (b & 0xff);
            }
            return number;
        }

        @Override
        public byte[] nextBytes(int length) {
            return function.apply(length);
        }
    }
}