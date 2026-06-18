package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import java.util.Collection;
import java.util.List;

public class Commands {

    private final Collection<Command> commands;

    public Commands(Collection<Command> commands) {
        this.commands = List.copyOf(commands);
    }

    public Collection<Command> getCommands() {
        return commands;
    }
}
