package com.ia.core.model.tsid;

import com.ia.core.model.TSID;

import java.time.Clock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Factory for generating Time-Sorted Unique Identifiers (TSID).
 * Thread-safe singleton with configurable node identification and bit allocation.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class TSIDFactory {

    private static final ReentrantLock LOCK = new ReentrantLock();

    public static final TSIDFactory INSTANCE = new TSIDFactory();
    public static final TSIDFactory INSTANCE_256 = newInstance256();
    public static final TSIDFactory INSTANCE_1024 = newInstance1024();
    public static final TSIDFactory INSTANCE_4096 = newInstance4096();

    private final int node;
    private final int nodeBits;
    private final int counterBits;
    private final int nodeMask;
    private final int counterMask;
    private final int randomBytes;
    private final long customEpoch;
    private final Clock clock;
    private final TSIDRandom random;

    private long lastTime;
    private int counter;

    /**
     * Creates a new factory with default configuration.
     */
    public TSIDFactory() {
        this(TSIDConfig.defaultConfig());
    }

    private TSIDFactory(TSIDConfig config) {
        this.customEpoch = config.getCustomEpoch();
        this.clock = config.getClock();
        this.random = config.getRandom();
        this.nodeBits = config.getNodeBits();
        this.counterBits = config.getCounterBits();
        this.node = config.getNode();
        this.counterMask = (1 << counterBits) - 1;
        this.nodeMask = (1 << nodeBits) - 1;
        this.randomBytes = ((counterBits - 1) / 8) + 1;
        this.lastTime = clock.millis();
        try {
            LOCK.lock();
            this.counter = getRandomValue();
        } finally {
            LOCK.unlock();
        }
    }

    /**
     * Creates a new factory with default configuration.
     *
     * @return TSIDFactory
     */
    public static TSIDFactory create() {
        return new TSIDFactory(TSIDConfig.defaultConfig());
    }

    /**
     * Creates a factory for up to 256 nodes (8 node bits, 14 counter bits).
     *
     * @return TSIDFactory
     */
    public static TSIDFactory newInstance256() {
        return new TSIDFactory(TSIDConfig.for256Nodes());
    }

    /**
     * Creates a factory for up to 256 nodes with specific node ID.
     *
     * @param node node identifier (0-255)
     * @return TSIDFactory
     */
    public static TSIDFactory newInstance256(int node) {
        return new TSIDFactory(new TSIDConfig.Builder().withNodeBits(TSIDConfig.NODE_BITS_256).withNode(node).build());
    }

    /**
     * Creates a factory for up to 1024 nodes (10 node bits, 12 counter bits).
     *
     * @return TSIDFactory
     */
    public static TSIDFactory newInstance1024() {
        return new TSIDFactory(TSIDConfig.for1024Nodes());
    }

    /**
     * Creates a factory for up to 1024 nodes with specific node ID.
     *
     * @param node node identifier (0-1023)
     * @return TSIDFactory
     */
    public static TSIDFactory newInstance1024(int node) {
        return new TSIDFactory(new TSIDConfig.Builder().withNodeBits(TSIDConfig.NODE_BITS_1024).withNode(node).build());
    }

    /**
     * Creates a factory for up to 4096 nodes (12 node bits, 10 counter bits).
     *
     * @return TSIDFactory
     */
    public static TSIDFactory newInstance4096() {
        return new TSIDFactory(TSIDConfig.for4096Nodes());
    }

    /**
     * Creates a factory for up to 4096 nodes with specific node ID.
     *
     * @param node node identifier (0-4095)
     * @return TSIDFactory
     */
    public static TSIDFactory newInstance4096(int node) {
        return new TSIDFactory(new TSIDConfig.Builder().withNodeBits(TSIDConfig.NODE_BITS_4096).withNode(node).build());
    }

    /**
     * Generates a new TSID.
     *
     * @return new TSID
     */
    public TSID generate() {
        final long time;
        final long counter;
        try {
            LOCK.lock();
            time = getTime() << TSIDConfig.RANDOM_BITS;
            counter = (long) this.counter & this.counterMask;
        } finally {
            LOCK.unlock();
        }
        final long nodePart = (long) this.node << this.counterBits;
        return new TSID(time | nodePart | counter);
    }

    /**
     * Gets the current time component.
     *
     * @return time in milliseconds since custom epoch
     */
    private long getTime() {
        long time = clock.millis();

        if (time <= this.lastTime) {
            this.counter++;
            int carry = this.counter >>> this.counterBits;
            this.counter &= this.counterMask;
            time = this.lastTime + carry;
        } else {
            this.counter = getRandomValue();
        }
        this.lastTime = time;
        return time - this.customEpoch;
    }

    /**
     * Gets a random counter value.
     *
     * @return random counter
     */
    private int getRandomCounter() {
        byte[] bytes = random.nextBytes(this.randomBytes);
        int value = 0;
        for (byte b : bytes) {
            value = (value << 8) | (b & 0xff);
        }
        return value & this.counterMask;
    }

    /**
     * Gets a random value combining thread ID and random counter.
     *
     * @return random value
     */
    private int getRandomValue() {
        int randomCounter = getRandomCounter();
        int threadId = (((int) (Thread.currentThread().threadId()) % 256) << (counterBits - 8));
        return (threadId | (randomCounter >> (counterBits - 8)));
    }

    /**
     * Gets the default singleton instance and generates a TSID.
     *
     * @return new TSID
     */
    public static TSID getTsid() {
        return INSTANCE.generate();
    }

    /**
     * Generates a TSID using the 256-node factory.
     *
     * @return new TSID
     */
    public static TSID getTsid256() {
        return INSTANCE_256.generate();
    }

    /**
     * Generates a TSID using the 1024-node factory.
     *
     * @return new TSID
     */
    public static TSID getTsid1024() {
        return INSTANCE_1024.generate();
    }

    /**
     * Generates a TSID using the 4096-node factory.
     *
     * @return new TSID
     */
    public static TSID getTsid4096() {
        return INSTANCE_4096.generate();
    }
}