/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import sun.tools.asm.Instruction;
import sun.tools.java.MemberDefinition;

public final class Label
extends Instruction {
    static int labelCount = 0;
    int ID = ++labelCount;
    int depth;
    MemberDefinition[] locals;

    public Label() {
        super(0L, -1, null);
    }

    Label getDestination() {
        Label label = this;
        if (this.next != null && this.next != this && this.depth == 0) {
            this.depth = 1;
            switch (this.next.opc) {
                case -1: {
                    label = ((Label)this.next).getDestination();
                    break;
                }
                case 167: {
                    label = ((Label)this.next.value).getDestination();
                    break;
                }
                case 18: 
                case 19: {
                    if (!(this.next.value instanceof Integer)) break;
                    Instruction instruction = this.next.next;
                    if (instruction.opc == -1) {
                        instruction = ((Label)instruction).getDestination().next;
                    }
                    if (instruction.opc == 153) {
                        if ((Integer)this.next.value == 0) {
                            label = (Label)instruction.value;
                        } else {
                            label = new Label();
                            label.next = instruction.next;
                            instruction.next = label;
                        }
                        label = label.getDestination();
                        break;
                    }
                    if (instruction.opc != 154) break;
                    if ((Integer)this.next.value == 0) {
                        label = new Label();
                        label.next = instruction.next;
                        instruction.next = label;
                    } else {
                        label = (Label)instruction.value;
                    }
                    label = label.getDestination();
                    break;
                }
            }
            this.depth = 0;
        }
        return label;
    }

    @Override
    public String toString() {
        String string = "$" + this.ID + ":";
        if (this.value != null) {
            string = string + " stack=" + this.value;
        }
        return string;
    }
}

