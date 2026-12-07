package com.ia.core.model.tsid;

import java.time.Instant;
import java.time.Clock;

/**
 * Configuration for TSID generation.
 * Handles node identifier, node bits, custom epoch, clock, and random generator settings.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class TSIDConfig {

    /** Default epoch: 2020-01-01T00:00:00.000Z */
    public static final long DEFAULT_EPOCH = Instant.parse("2020-01-01T00:00:00.000Z").toEpochMilli();

    /** Number of random bits in TSID */
    public static final int RANDOM_BITS = 22;

    /** Default node bits (10 = 1024 nodes) */
    public static final int DEFAULT_NODE_BITS = 10;

    /** Maximum node bits */
    public static final int MAX_NODE_BITS = 20;

    /** Predefined node bit configurations */
    public static final int NODE_BITS_256 = 8;
    public static final int NODE_BITS_1024 = 10;
    public static final int NODE_BITS_4096 = 12;

    /** System property for node identifier */
    private static final String PROPERTY_NODE = "tsidcreator.node";

    /** System property for node count */
    private static final String PROPERTY_NODE_COUNT = "tsidcreator.node.count";

    private final int node;
    private final int nodeBits;
    private final long customEpoch;
    private final Clock clock;
    private final TSIDRandom random;

    private TSIDConfig(Builder builder) {
        this.customEpoch = builder.customEpoch != null ? builder.customEpoch : DEFAULT_EPOCH;
        this.clock = builder.clock != null ? builder.clock : Clock.systemUTC();
        this.random = builder.random != null ? builder.random : TSIDRandom.secure();
        this.nodeBits = builder.nodeBits != null ? builder.nodeBits : resolveNodeBits();
        this.node = builder.node != null ? builder.node : resolveNode();
    }

    /**
     * Creates a default configuration.
     *
     * @return default TSIDConfig
     */
    public static TSIDConfig defaultConfig() {
        return new Builder().build();
    }

    /**
     * Creates a configuration for up to 256 nodes.
     *
     * @return TSIDConfig with 8 node bits
     */
    public static TSIDConfig for256Nodes() {
        return new Builder().withNodeBits(NODE_BITS_256).build();
    }

    /**
     * Creates a configuration for up to 1024 nodes.
     *
     * @return TSIDConfig with 10 node bits
     */
    public static TSIDConfig for1024Nodes() {
        return new Builder().withNodeBits(NODE_BITS_1024).build();
    }

    /**
     * Creates a configuration for up to 4096 nodes.
     *
     * @return TSIDConfig with 12 node bits
     */
    public static TSIDConfig for4096Nodes() {
        return new Builder().withNodeBits(NODE_BITS_4096).build();
    }

    /**
     * Resolves node bits from system properties.
     *
     * @return resolved node bits
     */
    private int resolveNodeBits() {
        String nodeCount = getProperty(PROPERTY_NODE_COUNT);
        if (nodeCount != null) {
            try {
                int count = Integer.parseInt(nodeCount);
                return (int) Math.ceil(Math.log(count) / Math.log(2));
            } catch (NumberFormatException ignored) {
            }
        }
        return DEFAULT_NODE_BITS;
    }

    /**
     * Resolves node identifier from system properties or generates random.
     *
     * @return resolved node identifier
     */
    private int resolveNode() {
        String nodeProp = getProperty(PROPERTY_NODE);
        if (nodeProp != null) {
            try {
                return Integer.parseInt(nodeProp) & ((1 << nodeBits) - 1);
            } catch (NumberFormatException ignored) {
            }
        }
        return random.nextInt() & ((1 << nodeBits) - 1);
    }

    /**
     * Gets a system property or environment variable.
     *
     * @param name property name
     * @return value or null
     */
    private static String getProperty(String name) {
        String property = System.getProperty(name);
        if (property != null && !property.isEmpty()) {
            return property;
        }
        String variable = System.getenv(name.toUpperCase().replace(".", "_"));
        if (variable != null && !variable.isEmpty()) {
            return variable;
        }
        return null;
    }

    public int getNode() {
        return node;
    }

    public int getNodeBits() {
        return nodeBits;
    }

    public int getCounterBits() {
        return RANDOM_BITS - nodeBits;
    }

    public long getCustomEpoch() {
        return customEpoch;
    }

    public Clock getClock() {
        return clock;
    }

    public TSIDRandom getRandom() {
        return random;
    }

    /**
     * Builder for TSIDConfig.
     */
    public static final class Builder {
        private Integer node;
        private Integer nodeBits;
        private Long customEpoch;
        private Clock clock;
        private TSIDRandom random;

        public Builder withNode(int node) {
            this.node = node;
            return this;
        }

        public Builder withNodeBits(int nodeBits) {
            if (nodeBits < 0 || nodeBits > MAX_NODE_BITS) {
                throw new IllegalArgumentException("Node bits must be between 0 and " + MAX_NODE_BITS);
            }
            this.nodeBits = nodeBits;
            return this;
        }

        public Builder withCustomEpoch(Instant customEpoch) {
            this.customEpoch = customEpoch.toEpochMilli();
            return this;
        }

        public Builder withClock(Clock clock) {
            this.clock = clock;
            return this;
        }

        public Builder withRandom(java.util.Random random) {
            if (random instanceof java.security.SecureRandom) {
                this.random = TSIDRandom.of((java.security.SecureRandom) random);
            } else {
                this.random = TSIDRandom.of(random);
            }
            return this;
        }

        public Builder withRandomFunction(java.util.function.IntSupplier randomFunction) {
            this.random = TSIDRandom.of(randomFunction);
            return this;
        }

        public TSIDConfig build() {
            return new TSIDConfig(this);
        }
    }
}