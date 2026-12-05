"""Render the fishbone, logical DFDs and decision-table figure with Python 3."""

from html import escape
from pathlib import Path


OUTPUT = Path(__file__).resolve().parent
INK = "#172c42"
LINE = "#405870"
MUTED = "#466079"
BLUE = "#eef5f8"
WHITE = "#ffffff"
FLOW_FONT_SIZE = 17


class Diagram:
    def __init__(self, width, height, title, subtitle):
        self.path = [
            f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" '
            f'viewBox="0 0 {width} {height}" role="img">',
            f"<title>{escape(title)}</title><desc>{escape(subtitle)}</desc>",
            '<defs><marker id="arrow" markerWidth="9" markerHeight="8" '
            'refX="8" refY="4" orient="auto" markerUnits="userSpaceOnUse">'
            f'<path d="M0 0 L9 4 L0 8 Z" fill="{LINE}"/></marker></defs>',
            '<g font-family="Arial, Liberation Sans, sans-serif">',
        ]
        self.box(0, 0, width, height, WHITE, stroke="none")
        self.text(54, 50, title, 30, bold=True)
        self.text(55, 82, subtitle, 16, fill=MUTED)

    def box(self, x, y, width, height, fill, *, stroke=LINE, radius=0):
        self.path.append(
            f'<rect x="{x}" y="{y}" width="{width}" height="{height}" rx="{radius}" '
            f'fill="{fill}" stroke="{stroke}" stroke-width="1.5"/>'
        )

    def line(self, points, *, arrow=False, width=1.7):
        coords = " ".join(f"{x},{y}" for x, y in points)
        tip = ' marker-end="url(#arrow)"' if arrow else ""
        self.path.append(
            f'<polyline points="{coords}" fill="none" stroke="{LINE}" '
            f'stroke-width="{width}" stroke-linejoin="round"{tip}/>'
        )

    def text(self, x, y, words, size=16, *, anchor="start", bold=False, fill=INK):
        weight = "700" if bold else "400"
        self.path.append(
            f'<text x="{x}" y="{y}" font-size="{size}" text-anchor="{anchor}" '
            f'font-weight="{weight}" fill="{fill}">{escape(words)}</text>'
        )

    def write(self, name):
        content = "\n".join([*self.path, "</g>", "</svg>", ""])
        (OUTPUT / name).write_text(content, encoding="utf-8")


def fishbone():
    diagram = Diagram(1390, 660, "Why an operating-room schedule can become infeasible",
                      "Hypotheses derived from the SurgiFlow work plan · SWE307 §5.4")
    diagram.line([(55, 328), (1082, 328)], arrow=True, width=3)
    diagram.box(1083, 274, 258, 108, BLUE, radius=14)
    diagram.text(1212, 315, "Conflicting or unsuitable", 19, anchor="middle", bold=True)
    diagram.text(1212, 343, "operating-room assignments", 18, anchor="middle")
    branches = [
        (72, True, "Case information", "Incomplete case needs", "Wrong duration input"),
        (382, True, "Rooms", "Missing capability", "Room is inactive"),
        (692, True, "Staff", "Qualification gap", "Staff unavailable"),
        (72, False, "Equipment", "Equipment unavailable", "Same item allocated twice"),
        (382, False, "Room preparation", "Setup time omitted", "Turnover interval overlaps"),
        (692, False, "Approval timing", "Availability changes", "Competing approvals"),
    ]
    for x, upper, title, first, second in branches:
        end = 142 if upper else 514
        diagram.line([(x + 155, end), (x + 280, 328)], arrow=True, width=2)
        for step, words in zip((0.29, 0.66), (first, second)):
            tail = (x + 155 + step * 125, end + step * (328 - end))
            diagram.line([(x, tail[1]), tail], arrow=True)
            diagram.text(x, tail[1] - 8, words, 16)
        diagram.text(x, 132 if upper else 545, title, 20, bold=True)
    diagram.line([(54, 585), (1341, 585)], width=1)
    diagram.text(54, 615, "Cause categories reflect case inputs, resource constraints and approval rules in PLAN §§5–8.", 16, fill=MUTED)
    diagram.write("01-fishbone.svg")


FLOWS = {
    "F01": "Sign-in / demo account request",
    "F02": "Session / accounts / sign-in error",
    "F03": "Case submission / cancellation",
    "F04": "Case result / error",
    "F05": "Proposal request",
    "F06": "Proposals / reasons / error",
    "F07": "Approval selection",
    "F08": "Booking outcome / error",
    "F09": "Case / board / registry / audit query",
    "F10": "Authorized view / error",
    "F11": "Register resource / block room",
    "F12": "Registry change result / error",
}

STORES = {
    "D1": "User / role records",
    "D2": "Case records",
    "D3": "Resource / availability records",
    "D4": "Assignment records",
    "D5": "Audit / pending event records",
}

SCHEDULE_INPUTS = [
    ("D2", [("in", "S01 Case requirements / state")]),
    ("D3", [("in", "S02 Resource / availability facts")]),
    ("D4", [("in", "S03 Existing allocations")]),
]
SCHEDULE_IO = [
    ("D2", [("in", "S01 Case requirements / state"), ("out", "S04 Updated case status")]),
    ("D3", [("in", "S02 Resource / availability facts")]),
    ("D4", [("in", "S03 Existing allocations"), ("out", "S05 Approved assignment")]),
]


def flow(diagram, start, end, label):
    diagram.line([start, end], arrow=True)
    x = (start[0] + end[0]) / 2
    diagram.text(x, (start[1] + end[1]) / 2 - 8, label, FLOW_FONT_SIZE, anchor="middle")


def dfd_context():
    diagram = Diagram(1280, 790, "Data flow diagram · Context",
                      "Case, resource registry, scheduling and read flows · Process 0")
    diagram.box(55, 122, 210, 550, BLUE)
    diagram.box(1015, 122, 210, 550, BLUE, radius=18)
    diagram.text(160, 388, "E1", 19, anchor="middle", bold=True)
    diagram.text(160, 419, "OR system users", 19, anchor="middle")
    diagram.text(1120, 388, "0", 19, anchor="middle", bold=True)
    diagram.text(1120, 419, "SurgiFlow", 19, anchor="middle")
    for index, (identifier, label) in enumerate(FLOWS.items()):
        y = 152 + index * 42 + (index // 2) * 5
        left, right = (265, y), (1015, y)
        start, end = (left, right) if index % 2 == 0 else (right, left)
        flow(diagram, start, end, f"{identifier}  {label}")
    diagram.text(55, 710, "E1 groups the five OR user roles. Authorization for registry changes is pending.", 17, fill=MUTED)
    diagram.text(55, 742, "Planned separately: broader registry updates, case or assignment modification, and readiness changes.", 17, fill=MUTED)
    diagram.write("06-dfd-context.svg")


def panel(diagram, top, height, identifier, title, flow_ids, stores):
    center = top + height / 2
    process_top = center - 53
    process_bottom = center + 53
    if flow_ids:
        diagram.box(54, center - 53, 195, 106, BLUE)
        diagram.text(151.5, center - 10, "E1", 16, anchor="middle", bold=True)
        diagram.text(151.5, center + 14, "OR system users", 17, anchor="middle")
    diagram.box(570, process_top, 230, 106, BLUE, radius=16)
    diagram.text(685, center - 23, identifier, 17, anchor="middle", bold=True)
    for index, line in enumerate(title):
        diagram.text(685, center + 2 + index * 21, line, 17, anchor="middle")
    for index, flow_id in enumerate(flow_ids):
        y = center + (index - (len(flow_ids) - 1) / 2) * 24 + 6
        left, right = (249, y), (570, y)
        start, end = (left, right) if int(flow_id[-1]) % 2 else (right, left)
        flow(diagram, start, end, f"{flow_id}  {FLOWS[flow_id]}")

    connection_count = sum(len(entries) for _, entries in stores)
    connection_index = 0
    stores_height = sum(39 + (len(entries) - 1) * 25 for _, entries in stores)
    stores_height += max(0, len(stores) - 1) * 10
    y = center - stores_height / 2
    for store, entries in stores:
        store_height = 39 + (len(entries) - 1) * 25
        diagram.box(1160, y, 280, store_height, WHITE)
        diagram.line([(1209, y), (1209, y + store_height)], width=1.5)
        diagram.text(1184, y + store_height / 2 + 6, store, 16, anchor="middle", bold=True)
        diagram.text(1220, y + store_height / 2 + 6, STORES[store], 16)
        for entry_index, (direction, label) in enumerate(entries):
            port_y = y + 21 + entry_index * 25
            inner_y = center + (connection_index - (connection_count - 1) / 2) * 13
            points = [(800, inner_y), (840, inner_y), (882, port_y), (1160, port_y)]
            diagram.line(points if direction == "out" else points[::-1], arrow=True)
            diagram.text(1020, port_y - 6, label, FLOW_FONT_SIZE, anchor="middle")
            connection_index += 1
        y += store_height + 10
    return process_top, process_bottom


def dfd_level_0():
    diagram = Diagram(1470, 1400, "Data flow diagram · Level 0",
                      "Processes 1.0–5.0 decompose SurgiFlow. Repeated IDs refer to the same entity or store.")
    panel(diagram, 102, 142, "1.0", ["Start user session"], ["F01", "F02"],
          [("D1", [("in", "User identity / role data")])])
    diagram.line([(54, 250), (1440, 250)], width=0.8)
    panel(diagram, 257, 262, "2.0", ["Submit or cancel case"], ["F03", "F04"], [
        ("D2", [("in", "Existing case"), ("out", "New or cancelled case")]),
        ("D4", [("in", "Active case allocation"), ("out", "Cancelled allocation")]),
        ("D5", [("out", "Submission / cancellation audit")]),
    ])
    diagram.line([(54, 528), (1440, 528)], width=0.8)
    panel(diagram, 535, 330, "3.0", ["Generate and approve", "schedule proposals"], ["F05", "F06", "F07", "F08"],
          [*SCHEDULE_IO, ("D5", [("out", "S06 Scheduling audit / event")])])
    diagram.line([(54, 875), (1440, 875)], width=0.8)
    panel(diagram, 882, 248, "4.0", ["Provide authorized views"], ["F09", "F10"], [
        ("D2", [("in", "Case status / details")]),
        ("D3", [("in", "Registry / room block data")]),
        ("D4", [("in", "Approved schedule data")]),
        ("D5", [("in", "Audit history only")]),
    ])
    diagram.line([(54, 1140), (1440, 1140)], width=0.8)
    panel(diagram, 1148, 142, "5.0", ["Register resources and", "record room blocks"], ["F11", "F12"], [
        ("D3", [("in", "Registry / room block data"), ("out", "New resource / room block")]),
    ])
    diagram.text(54, 1325, "Planned separately: broader registry updates, case or assignment modification, and readiness changes.",
                 17, fill=MUTED)
    diagram.text(54, 1357, "Boxes show external entities, rounded boxes show processes, and divided rectangles show logical stores.",
                 16, fill=MUTED)
    diagram.write("07-dfd-level-0.svg")


def dfd_level_1():
    diagram = Diagram(1470, 984, "Data flow diagram · Level 1",
                      "Decomposition of process 3.0 · Generate and approve schedule proposals")
    _, generation_bottom = panel(diagram, 126, 174, "3.1", ["Check request, generate", "and filter candidates"], ["F05"],
                                 SCHEDULE_INPUTS)
    rank_top, _ = panel(diagram, 312, 162, "3.2", ["Rank feasible options", "and prepare result"], ["F06"],
                        [("D5", [("out", "S06a Proposal audit")])])
    diagram.line([(685, generation_bottom), (685, rank_top)], arrow=True)
    diagram.text(703, (generation_bottom + rank_top) / 2 + 5,
                 "T01  Feasible candidates / reasons / error", FLOW_FONT_SIZE)
    diagram.line([(54, 487), (1440, 487)], width=0.8)
    panel(diagram, 522, 322, "3.3", ["Authorize, recheck and", "confirm valid booking"], ["F07", "F08"],
          [*SCHEDULE_IO, ("D5", [("out", "S06b Booking/denial audit + event")])])
    diagram.text(54, 902, "3.3 reads fresh planning facts when approval is requested. Successful approval writes S04, S05 and the booking event together.",
                 16, fill=MUTED)
    diagram.text(54, 929, "S06a and S06b partition the parent’s S06 flow. T01 stays within process 3.0.", 16, fill=MUTED)
    diagram.text(54, 956, "Resource registration and room blocks belong to sibling process 5.0. Scheduling reads their data from D3.",
                 16, fill=MUTED)
    diagram.write("08-dfd-level-1.svg")


def markdown_table(markdown, heading):
    table = markdown.split(f"### {heading}\n\n", 1)[1].split("\n\n", 1)[0]
    lines = table.splitlines()
    return [[cell.strip() for cell in line.strip("|").split("|")] for line in [lines[0], *lines[2:]]]


def draw_table(diagram, x, y, rows, widths):
    for index, row in enumerate(rows):
        top = y + index * 25
        fill = BLUE if index == 0 else WHITE if index % 2 else "#f7fafb"
        diagram.box(x, top, sum(widths), 25, fill, stroke="none")
        diagram.line([(x, top + 25), (x + sum(widths), top + 25)], width=0.55)
        left = x
        for column, (word, width) in enumerate(zip(row, widths, strict=True)):
            centered = 0 < column < 5
            diagram.text(left + (width / 2 if centered else 8), top + 17, word, 14,
                         anchor="middle" if centered else "start", bold=index == 0)
            left += width


def decision_tables():
    markdown = (OUTPUT.parent / "decision-tables.md").read_text(encoding="utf-8")
    diagram = Diagram(1470, 905, "Decision tables · Feasibility and approval",
                      "Each reduced table maps all 16 original combinations to five rules with the same outcomes.")
    for x, section, title in [(54, "candidate", "Candidate feasibility"), (752, "approval", "Booking approval")]:
        diagram.text(x, 126, f"{title} · full rules", 19, bold=True)
        draw_table(diagram, x, 142, markdown_table(markdown, f"Full {section} rules"),
                   [67, 69, 67, 92, 83, 283])
        diagram.text(x, 610, f"{title} · reduced rules", 19, bold=True)
        draw_table(diagram, x, 626, markdown_table(markdown, f"Reduced {section} rules"),
                   [67, 69, 67, 92, 83, 150, 133])
    diagram.text(54, 821, "Y = satisfied    N = failed    – = outcome independent of the condition", 16, fill=MUTED)
    diagram.text(54, 849, "Exclusion still derives reasons from failed hard checks. Confirmation follows a successful commit.", 16, fill=MUTED)
    diagram.write("09-decision-tables.svg")


def add_uml_backgrounds():
    # PlantUML sets the root CSS background. Use a white rectangle as well for SVG importers.
    background = '<rect id="page-background" width="100%" height="100%" fill="#ffffff"/>'
    for source in sorted(OUTPUT.glob("*.puml")):
        exported = source.with_suffix(".svg")
        svg = exported.read_text(encoding="utf-8")
        if background not in svg:
            before, title_end, after = svg.partition("</title>")
            if not title_end:
                raise ValueError(f"PlantUML title missing in {exported.name}")
            exported.write_text(before + title_end + background + after, encoding="utf-8")


if __name__ == "__main__":
    fishbone()
    dfd_context()
    dfd_level_0()
    dfd_level_1()
    decision_tables()
    add_uml_backgrounds()
