package dev.timorousshadow.steelfront.relic;

import java.util.LinkedHashMap;
import java.util.Map;

public final class PowerList {
    public record Power(String name, int seconds) {
    }

    public static final int COUNT = 12;
    public static final Map<String, Power[]> ALL = new LinkedHashMap<>();

    static {
        add("mjolnir", "Thunder strike 2, Storm call 15, Chain lightning 5, Thunder leap 6, Static shield 20, Thunderclap 7, Lightning road 8, Ring of thunder 14, Magnetise 8, Overcharge 30, Flash step 4, Judgement 40");
        add("gungnir", "Triple throw 4, Piercing light 6, Spear rain 14, Odin's sight 20, Spear step 5, Pin down 8, Ring of spears 12, War cry 25, Spear wall 15, Wide sweep 4, Sky spear 10, Ragnarok 45");
        add("excalibur", "Light storm 6, Holy pillar 8, Dash slash 4, Blade spin 5, Radiant heal 20, Blinding flash 10, Sword rain 14, Royal guard 25, Rising slash 6, Purify 15, Cross cut 6, King's wrath 45");
        add("poseidon_trident", "Twin waves 10, Tidal ring 20, Riptide 3, Whirlpool 15, Geyser 6, Healing rain 25, Water jet 4, Bubble shield 20, Drown 10, Call the rain 30, Sea's blessing 30, Tsunami 60");
        add("gravity_gauntlet", "Gravity crush 6, Lift off 8, Repulse 5, Pull in 5, Zero gravity 20, Rock throw 4, Gravity well 15, Orbit 15, Swap places 5, Feather leap 6, Earthquake 20, Singularity 45");
        add("black_hole_orb", "Dark pulse 4, Twin holes 25, White hole 10, Event horizon 20, Void blink 4, Swallow shots 20, Item pull 5, Stretch 8, Dark matter 15, Slow orbit 20, Warp foes 12, Collapse 45");
        add("meteor_staff", "Meteor shower 25, Fire line 5, Ring of fire 12, Comet dash 6, Lava burst 8, Heat wave 8, Falling stars 14, Magma armour 25, Ember rain 12, Smoke screen 15, Crash landing 10, Extinction 60");
        add("ban_hammer", "Ground slam 5, Anvil drop 5, Anvil rain 14, Kick back 4, Jail 12, Sky launch 6, Hammer spin 6, Time out 12, Summon 6, Warning bell 15, Staff aura 30, Final verdict 45");
        add("aegis_core", "Chest beam 5, Scatter shot 4, Shock wave 6, Jet dash 3, Force field 20, Scan 12, Repair 25, Countermeasures 20, Ground pound 8, Overdrive 30, Light volley 10, Core burst 45");
        add("icarus_wings", "Sky dash 3, Feather storm 8, Wing gust 5, Dive bomb 8, Updraft 8, Sun flare 12, Shared glide 20, Feather shield 20, Tornado 18, Sky step 5, Healing feathers 20, Phoenix 60");
        add("hermes_boots", "Dash 2, Blink 3, Super jump 4, Whirlwind 15, Team speed 25, Ground skid 6, Afterimage 15, Sonic run 6, Hit and run 6, Trip 10, Return point 2, Hundred steps 30");
        add("helm_of_hades", "Shadow step 5, Fear 10, Soul drain 8, Dark cloud 12, Grasping hands 12, Soul sight 15, Soul rain 14, Ghost walk 20, Curse 10, Shade burst 6, Reaper's ring 20, Gates of the underworld 45");
        add("storm_cloak", "Lightning bolt 3, Wind wall 15, Cyclone 18, Static field 15, Cloud ride 6, Thunder roar 8, Hail 14, Charged dash 4, Eye of the storm 25, Ball lightning 8, Lifting gust 6, Hurricane 45");
        add("titan_belt", "Stomp 4, Shock line 6, Titan roar 10, Titan leap 7, Boulder 5, Stone skin 25, Giant clap 6, Body slam 8, Mountain strength 30, Tremors 18, Heavy ground 12, Titanfall 45");
        add("time_stopper", "Slow time 12, Speed up 25, Freeze one 8, Skip ahead 3, Echo strike 7, Stop shots 20, Return point 2, Age 10, Time bomb 10, Mend wounds 20, Loop 18, Shattered time 45");
        add("portal_ring", "Star step 3, Swap 5, Bring here 6, Send away 6, Portal punch 4, Go home 20, Return point 2, Scatter 12, Call friends 25, Void gate 10, Triple step 8, Portal storm 45");
        add("weather_orb", "Clear sky 10, Rain 10, Thunderstorm 10, Sunbeam 6, Frost breath 6, Wind gust 5, Lightning 3, Hail 14, Rainbow 20, Daytime 10, Night 10, Perfect storm 45");
        add("midas_glove", "Golden touch 6, Gold road 6, Golden armour 25, Coin burst 4, Gold field 12, Treasure sense 15, Golden spikes 7, Lucky charm 30, Heavy gold 10, Golden pillar 8, Feast 20, Golden age 45");
        add("rewind_watch", "Rewind me 8, Return point 2, Second chance 30, Rewind foes 10, Mend gear 20, Cleanse 10, Replay hit 6, Slow hands 12, Reset powers 60, Borrowed time 20, Heal friends 20, Paradox 45");
        add("dragon_whistle", "Fire breath 4, Dragon roar 8, Wing beat 5, Fire bombs 8, Dragon dive 7, Dragon sight 15, Acid cloud 14, Scale armour 25, Tail sweep 5, Dragon's heart 20, Fire circle 12, Dragon storm 45");
    }

    private PowerList() {
    }

    private static void add(String id, String list) {
        String[] each = list.split(", ");
        Power[] out = new Power[each.length];
        for (int i = 0; i < each.length; i++) {
            int cut = each[i].lastIndexOf(' ');
            out[i] = new Power(each[i].substring(0, cut), Integer.parseInt(each[i].substring(cut + 1)));
        }
        ALL.put(id, out);
    }
}
