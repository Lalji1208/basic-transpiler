package de.hft_stuttgart.cpl.ast;

import java.util.ArrayList;
import java.util.List;

public class ProgramNode {

    private final List<LineNode> lines = new ArrayList<>();

    public void addLine(
            LineNode line) {

        lines.add(line);
    }

    public List<LineNode> getLines() {

        return lines;
    }
}