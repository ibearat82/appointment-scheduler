"""Renders the project's simple PlantUML class diagrams with Graphviz.

Supports the subset used in docs/diagrams: class / interface / enum blocks
with <<stereotypes>>, "--" between fields and methods, {static} members,
and the relations <|--, <|.., -->, ..> (with optional labels). Hidden
layout links and notes are skipped.

Usage: python3 puml2dot.py 2-dto.puml   (writes 2-dto.dot and 2-dto.png)
"""
import html
import re
import subprocess
import sys
import pathlib

HEAD_FILL = "#DCE9F5"
BORDER = "#2F5597"
FONT = "Helvetica"

BLOCK = re.compile(r'^(class|interface|enum)\s+(?:"[^"]+"\s+as\s+)?(\w+)((?:\s*<<[^>]+>>)*)\s*\{\s*$')
DISPLAY = re.compile(r'^(?:class|interface|enum)\s+"([^"]+)"\s+as\s+(\w+)')
RELATION = re.compile(r'^(\w+)\s+(<\|--|<\|\.\.|-->|\.\.>)\s+(\w+)(?:\s*:\s*(.*))?$')
BARE = re.compile(r'^(?:interface|class)\s+(\w+)\s*$')


def member_html(text):
    static = "{static}" in text
    text = text.replace("{static}", "").strip()
    text = re.sub(r"^([+\-#~])\s+", r"\1", text)
    out = html.escape(text)
    return f"<U>{out}</U>" if static else out


def node_label(kind, name, display, stereos, fields, methods):
    rows = []
    stereo = "".join(f"&#171;{html.escape(s)}&#187;<BR/>" for s in stereos)
    title = html.escape(display or name)
    if kind == "interface" or "Spring Security" in stereos:
        title = f"<I>{title}</I>"
    rows.append(f'<TR><TD BGCOLOR="{HEAD_FILL}" CELLPADDING="6"><FONT POINT-SIZE="12">{"<I>" + stereo + "</I>" if stereo else ""}{title}</FONT></TD></TR>')
    if kind == "enum":
        body = "<BR ALIGN=\"LEFT\"/>".join(html.escape(f.strip()) for f in fields)
        rows.append(f'<TR><TD ALIGN="LEFT" BALIGN="LEFT" CELLPADDING="5">{body}<BR ALIGN="LEFT"/></TD></TR>')
    else:
        for section in (fields, methods):
            body = "".join(f"{member_html(m)}<BR ALIGN=\"LEFT\"/>" for m in section) or " "
            rows.append(f'<TR><TD ALIGN="LEFT" BALIGN="LEFT" CELLPADDING="5">{body}</TD></TR>')
    return ('<<TABLE BORDER="0" CELLBORDER="1" CELLSPACING="0" COLOR="' + BORDER + '">'
            + "".join(rows) + "</TABLE>>")


def convert(src):
    lines = [l.rstrip() for l in src.read_text().split("\n")]
    title, nodes, edges = "", [], []
    i = 0
    while i < len(lines):
        line = lines[i].strip()
        if line.startswith("title "):
            title = line[6:]
        elif line.startswith("note "):
            while not lines[i].strip().startswith("end note"):
                i += 1
        else:
            m = BLOCK.match(line)
            if m:
                kind, name, st = m.group(1), m.group(2), m.group(3)
                dm = DISPLAY.match(line)
                stereos = re.findall(r"<<([^>]+)>>", st)
                fields, methods, cur = [], [], None
                cur = fields
                i += 1
                while lines[i].strip() != "}":
                    t = lines[i].strip()
                    if t == "--":
                        cur = methods
                    elif t:
                        cur.append(t)
                    i += 1
                if kind == "interface" and not methods:
                    methods, fields = fields, []
                nodes.append((name, node_label(kind, name, dm.group(1) if dm else None, stereos, fields, methods)))
            elif BARE.match(line):
                name = BARE.match(line).group(1)
                kind = line.split()[0]
                nodes.append((name, node_label(kind, name, None, [], [], [])))
            elif "-[hidden]" in line:
                h = re.match(r"^(\w+)\s+-\[hidden\](down|right)-\s+(\w+)", line)
                if h:
                    edges.append((h.group(1), "hidden-" + h.group(2), h.group(3), None))
            else:
                r = RELATION.match(line)
                if r and "hidden" not in line:
                    a, op, b, label = r.groups()
                    edges.append((a, op, b, label))
        i += 1

    out = ["digraph G {", '  graph [rankdir=TB, nodesep=0.5, ranksep=0.7, fontname="%s", fontsize=13, labelloc=t, label="%s", pad=0.2, bgcolor=white];' % (FONT, html.escape(title)),
           f'  node [shape=plaintext, fontname="{FONT}", fontsize=11];',
           f'  edge [fontname="{FONT}", fontsize=10, color="#44546A", arrowsize=0.8];']
    for name, label in nodes:
        out.append(f"  {name} [label={label}];")
    for a, op, b, label in edges:
        lab = f', label=" {html.escape(label)}"' if label else ""
        if op == "<|--":
            out.append(f'  {a} -> {b} [dir=back, arrowtail=empty{lab}];')
        elif op == "<|..":
            out.append(f'  {a} -> {b} [dir=back, arrowtail=empty, style=dashed{lab}];')
        elif op == "-->":
            out.append(f'  {a} -> {b} [arrowhead=vee{lab}];')
        elif op == "hidden-down":
            out.append(f'  {a} -> {b} [style=invis];')
        elif op == "hidden-right":
            out.append(f'  {{rank=same; {a}; {b};}}')
        elif op == "..>":
            out.append(f'  {a} -> {b} [arrowhead=vee, style=dashed{lab}];')
    out.append("}")
    dot = src.with_suffix(".dot")
    dot.write_text("\n".join(out) + "\n")
    subprocess.run(["dot", "-Tpng", "-Gdpi=150", str(dot), "-o", str(src.with_suffix(".png"))], check=True)


for name in sys.argv[1:]:
    convert(pathlib.Path(name))
