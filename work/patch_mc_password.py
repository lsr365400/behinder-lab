# -*- coding: utf-8 -*-
"""Patch MainController add-shell dialog: keep password field visible in customized mode.

All backslashes are built via chr(92) so no escape sequences appear in this file.
"""
import io

P = "D:/" + chr(20912) + chr(34638) + chr(20108) + chr(24320) + "/work/decompiled-src/net/rebeyond/behinder/ui/controller/MainController.java"

BS = chr(92)


def esc(cp):
    return BS + "u" + cp


LINK = esc("8fde") + esc("63a5") + esc("5bc6") + esc("7801") + esc("ff1a")      # password label text
XIEYI = esc("4f20") + esc("8f93") + esc("534f") + esc("8bae") + esc("ff1a")     # protocol label text

src = io.open(P, encoding="utf-8").read()
lines = src.split("\n")


def expect(idx, needle):
    assert needle in lines[idx], (idx + 1, repr(lines[idx]), needle)


# --- E: save logic, custom protocol must also keep + validate password ---
expect(931, 'equals("legacy")')
expect(936, 'password = "";')
expect(937, "checkPassword(password)")
newE = [
    '            if (!transTypeGroup.getSelectedToggle().getUserData().equals("legacy")) {',
    '                if (!this.checkTransProtocolId(this.transProtocolCombo)) {',
    '                    return;',
    '                }',
    '                transProtocolId = (Integer)this.transProtocolCombo.getUserData();',
    '            }',
    '            if (!this.checkPassword(password)) {',
    '                return;',
    '            }',
]
assert len(newE) == 9
lines[931:940] = newE

# --- D: edit mode, load password regardless of mode ---
expect(911, '"transProtocolId") < 0')
expect(912, "passText.setText")
expect(913, "else {")
newD = [
    '            passText.setText(shellObj.getString("password"));',
    '            if (shellObj.getInt("transProtocolId") >= 0) {',
    '                TransProtocol transProtocol;',
    '                transProtocol = this.transProtocolDao.findTransProtocolById(shellObj.getInt("transProtocolId"));',
    '                this.transProtocolCombo.getSelectionModel().select(transProtocol.getName());',
    '            }',
]
assert len(newD) == 6
lines[911:918] = newD

# --- C: customized branch, show combo at (1,3) + password row at (1,7) ---
expect(829, "getChildren().get(6)")
expect(830, "remove(passText)")
expect(831, "transProtocolCombo, 1, 3")
newC = [
    '                passLabel.setText("' + XIEYI + '");',
    '                vpsInfoPane.add(this.transProtocolCombo, 1, 3);',
    '                vpsInfoPane.getChildren().remove(extraPassLabel);',
    '                vpsInfoPane.add(extraPassLabel, 0, 7);',
    '                vpsInfoPane.add(passText, 1, 7);',
]
assert len(newC) == 5
lines[829:832] = newC

# --- B: legacy branch, label back to password, drop extra row ---
expect(824, "getChildren().get(6)")
expect(824, LINK)
expect(825, "remove(this.transProtocolCombo)")
expect(826, "passText, 1, 3")
newB = [
    '                passLabel.setText("' + LINK + '");',
    '                vpsInfoPane.getChildren().remove(this.transProtocolCombo);',
    '                vpsInfoPane.getChildren().remove(extraPassLabel);',
    '                vpsInfoPane.add(passText, 1, 3);',
]
assert len(newB) == 4
lines[824:827] = newB

# --- A: named password label + spare label for the extra row ---
expect(814, 'new Label("' + LINK + '"), 0, 3);')
newA = [
    '        final Label passLabel = new Label("' + LINK + '");',
    '        vpsInfoPane.add(passLabel, 0, 3);',
    '        final Label extraPassLabel = new Label("' + LINK + '");',
]
assert len(newA) == 3
lines[814:815] = newA

out = "\n".join(lines)
assert "getChildren().get(6)" not in out
io.open(P, "w", encoding="utf-8", newline="").write(out)
print("patched OK, lines:", len(lines))
