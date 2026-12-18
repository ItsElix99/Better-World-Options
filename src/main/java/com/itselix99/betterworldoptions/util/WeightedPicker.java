package com.itselix99.betterworldoptions.util;

import java.util.Collection;
import java.util.Random;

public class WeightedPicker {
    public WeightedPicker() {
    }

    public static int getTotalWeight(Collection<? extends Entry> entries) {
        int i = 0;

        for(Entry entry : entries) {
            i += entry.weight;
        }

        return i;
    }

    public static <E extends Entry> E pick(Random random, Collection<E> entries, int totalWeight) {
        if (totalWeight <= 0) {
            throw new IllegalArgumentException();
        } else {
            int i = random.nextInt(totalWeight);

            for(Entry entry : entries) {
                i -= entry.weight;
                if (i < 0) {
                    return (E)entry;
                }
            }

            return null;
        }
    }

    public static <E extends Entry> E pick(Random random, Collection<E> entries) {
        return pick(random, entries, getTotalWeight(entries));
    }

    public static int getTotalWeight(Entry[] entries) {
        int i = 0;

        for(Entry entry : entries) {
            i += entry.weight;
        }

        return i;
    }

    public static <E extends Entry> E pick(Random random, E[] entries, int totalWeight) {
        if (totalWeight <= 0) {
            throw new IllegalArgumentException();
        } else {
            int i = random.nextInt(totalWeight);

            for(E entry : entries) {
                i -= entry.weight;
                if (i < 0) {
                    return entry;
                }
            }

            return null;
        }
    }

    public static <E extends Entry> E pick(Random random, E[] entries) {
        return pick(random, entries, getTotalWeight(entries));
    }

    public static class Entry {
        protected int weight;

        public Entry(int weight) {
            this.weight = weight;
        }
    }
}