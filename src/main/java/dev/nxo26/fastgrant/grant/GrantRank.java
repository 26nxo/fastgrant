package dev.nxo26.fastgrant.grant;

public final class GrantRank {

    private final String name;
    private final int weight;
    private final String prefix;

    public GrantRank(String name, int weight, String prefix) {
        this.name = name;
        this.weight = weight;
        this.prefix = prefix;
    }

    public String getName() {
        return this.name;
    }

    public int getWeight() {
        return this.weight;
    }

    public String getPrefix() {
        return this.prefix;
    }
}
