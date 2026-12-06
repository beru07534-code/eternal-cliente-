package abeja.client.module;

public abstract class Setting {
    public final String name;

    protected Setting(String name) { this.name = name; }

    public abstract String display();

    /** dir = +1 (clic izquierdo) o -1 (clic derecho). */
    public abstract void step(int dir);

    public static class Bool extends Setting {
        public boolean value;

        public Bool(String name, boolean value) { super(name); this.value = value; }

        @Override public String display() { return value ? "ON" : "OFF"; }
        @Override public void step(int dir) { value = !value; }
    }

    public static class Num extends Setting {
        public double value;
        public final double min, max, inc;

        public Num(String name, double value, double min, double max, double inc) {
            super(name);
            this.value = value; this.min = min; this.max = max; this.inc = inc;
        }

        @Override public String display() { return String.format("%.2f", value); }

        @Override public void step(int dir) {
            double v = Math.round((value + dir * inc) / inc) * inc;
            value = Math.max(min, Math.min(max, v));
        }
    }
}
