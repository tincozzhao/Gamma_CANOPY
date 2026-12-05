# Leave + Park — reviewed routes

Driver Station selections, in the Pedro group:

- **Red Leave + Park**
- **Blue Leave + Park**

The Java routes now match the corrected saved Pedro visualizer projects. The
user's two intermediate waypoints are retained. Starting and parking centers were
moved inward so an 18 × 18 inch footprint does not extend through the perimeter.
The intake and shooter remain off; the gate remains closed.

## Coordinate convention

Use the current Pedro visualizer orientation: origin bottom left, +X right, +Y up.
The visualizer's input limits are **141.5 × 141.5 inches**, and the Java route now
uses that same span. This is the visualizer coordinate span, not a statement that
every physical competition field measures exactly 141.5 inches. Check physical
field measurements and tape before testing. The earlier 144-inch, rotated-sketch
coordinates have been replaced; do not mix those older coordinates with these.

All poses are robot-center coordinates. Red faces right (0 degrees); blue faces
left (180 degrees). Heading stays constant throughout all three straight paths.
Blue is a full 180-degree rotation of red: `(x, y) -> (141.5-x, 141.5-y)`, with
heading rotated by 180 degrees. Pedro's Duplicate mirrored command alone only
reflects left/right and does not perform this full alliance rotation.

| Position | Red center (X, Y), heading 0° | Blue center (X,Y), heading 180° |
| --- | --- | --- |
| Start | (9, 129.5) | (132.5, 12) |
| Leave wall | (20.62, 128.42) | (120.88, 13.08) |
| Approach loading zone | (19.15, 115.18) | (122.35, 26.32) |
| Park | (15, 114.16) | (126.5, 27.34) |

The planned center travels approximately **29.3 inches**. Preview duration is not
a prediction of actual robot performance.

## Starting placement and footprint

The visualizer and Java code currently use the confirmed 18 × 18 inch maximum
planning footprint. Before testing, measure the real fore/aft and side-to-side
footprint, including projections. Set `ROBOT_LENGTH` and `ROBOT_WIDTH` in
`LeaveParkRoute.java` to those measurements and match the visualizer.
The Java start and park wall offsets automatically follow the entered length;
resynchronize the preview's centers if the dimensions change.

- Red: rear against the **left wall**, facing right. With an 18-inch footprint,
  center is X=9, Y=129.5. There is 3 inches of clearance to the top wall and the
  robot starts outside the loading zone.
- Blue: rear against the **right wall**, facing left. Center is X=132.5, Y=12.
  There is 3 inches of clearance to the bottom wall.
- Red park footprint: X=6–24, Y=105.16–123.16.
- Blue park footprint: X=117.5–135.5, Y=18.34–36.34.

Both parked footprints have a **6-inch gap to the nearest wall** and overlap the
nominal 11-inch-deep loading zone by approximately **5 inches**. The other axis
also overlaps the loading zone substantially. Confirm this against actual tape,
not just the robot-center point. The unit checks use nominal red-zone bounds
X=0–11, Y=94.5–118.5, and their rotated blue equivalent; field tolerances still
apply.

If the localization reference is not the robot's geometric center, account for
that physical offset before using these poses.

## Scoring intent

BIOBUZZ TU09 sections 10.5.4–10.5.5 award 3 AUTO points for LEAVE and 5 for PARK.
Both are assessed at the end of AUTO: the robot must no longer contact the
perimeter wall and must be at least partially in its loading zone. G304 requires
a wall-touching start outside the loading zone. These corrected routes target
that combination; actual points depend on the physical robot's final position.

Official manual:
https://ftc-resources.firstinspires.org/ftc/game/cm-html/BIOBUZZ%20Competition%20Manual%20-%20TU09.htm

Do not back all the way into the wall when parking: that would fail the LEAVE
criterion at the end of AUTO. Coordinate the route with the alliance partner;
both robots using the same parking target would conflict.

## On-robot requirements

The existing localization and Foresight tuning gates remain in place. These modes
show a setup message and do not drive while calibration is incomplete. See
PEDRO_SETUP.md. No physical tuning values were invented during this review.

Each segment checks the estimated endpoint within 1.5 inches and 5 degrees.
Driving stops after a segment timeout of 8 seconds or an overall 25-second
limit. A failed segment stops instead of advancing. At the end, drive power is
zeroed and the program remains idle through AUTO; it does not keep correcting
under power into the AUTO/TELEOP transition.

No robot deployment or physical verification has been performed. Encoder/IMU
estimates cannot detect all slip, collisions, or incorrect physical placement.

## Files and regression checks

- `pedro/LeaveParkRoute.java`: shared corrected geometry.
- `pedro/opmode/LeaveParkAuto.java`: execution, deadlines, and stopping.
- `pedro/opmode/RedLeavePark.java`: red mode.
- `pedro/opmode/BlueLeavePark.java`: blue mode.
- `TeamCode/src/test/.../LeaveParkRouteTest.java`: exact reviewed points,
  alliance rotation, wall-touching starts, zone overlap, swept footprint bounds,
  parking with allowed position/heading errors, and continuous headings.
