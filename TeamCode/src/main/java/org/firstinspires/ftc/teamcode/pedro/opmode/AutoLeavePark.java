package org.firstinspires.ftc.teamcode.pedro.opmode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.pedro.LeaveParkRoute;
import org.firstinspires.ftc.teamcode.pedro.LeaveParkRoute.Alliance;
import org.firstinspires.ftc.teamcode.pedro.PedroRobot;

/**
 * AutoLeavePark is the abstract base class for autonomous routines executing the Leave + Park sequence.
 */
public abstract class AutoLeavePark extends LinearOpMode {

    public static final double SEGMENT_TIMEOUT = 8.0;
    public static final double POWERED_AUTO_DEADLINE = 25.0;

    protected abstract Alliance alliance();

    private static double headingError(Pose a, Pose b) {
        return Math.abs(Math.atan2(Math.sin(a.heading() - b.heading()), Math.cos(a.heading() - b.heading())));
    }

    private boolean followLeg(PedroRobot robot, Follower follower, Path path, Pose target,
                              ElapsedTime autoTime, double deadline, String stage, double positionTolerance, double angleTolerance) {
        if (!opModeIsActive() || autoTime.seconds() >= deadline) return false;
        robot.follow(path);
        ElapsedTime segmentTime = new ElapsedTime();
        while (opModeIsActive() && follower.isBusy() && autoTime.seconds() < deadline
                && segmentTime.seconds() < SEGMENT_TIMEOUT) {
            robot.update();
            telemetry.addData("Stage", stage);
            telemetry.addData("Pose", follower.pose());
            telemetry.addData("Auto elapsed", "%.1f s", autoTime.seconds());
            telemetry.update();
            idle();
        }
        if (!opModeIsActive()) return false;
        boolean reached = !follower.isBusy()
                && follower.pose().distance(target) <= positionTolerance
                && headingError(follower.pose(), target) <= angleTolerance;
        if (!reached) robot.stop();
        return reached;
    }

    @Override public final void runOpMode() throws InterruptedException {
        PedroRobot robot = new PedroRobot(hardwareMap);
        try {
            Pose[] routePoses = LeaveParkRoute.poses(alliance());
            Path[] routePaths = LeaveParkRoute.paths(routePoses);
            Follower follower;
            try { follower = robot.enableAutonomous(); }
            catch (IllegalStateException e) {
                while (opModeInInit()) {
                    telemetry.addData("Setup required", e.getMessage());
                    telemetry.addLine("See LEAVE_PARK.md"); telemetry.update(); idle();
                }
                return;
            }
            follower.setPose(routePoses[0]);
            while (opModeInInit()) {
                telemetry.addData("Auto", "%s Leave + Park", alliance());
                telemetry.addData("Start center", routePoses[0]);
                telemetry.addData("Park pose", routePoses[3]);
                telemetry.update(); idle();
            }
            waitForStart();
            if (isStopRequested()) return;
            ElapsedTime autoTime = new ElapsedTime();
            boolean routeFinished = true;
            for (int i = 0; i < routePaths.length; i++) {
                if (!followLeg(robot, follower, routePaths[i], routePoses[i + 1], autoTime,
                        POWERED_AUTO_DEADLINE, "Leave + Park segment " + (i + 1),
                        LeaveParkRoute.POSITION_TOLERANCE, LeaveParkRoute.HEADING_TOLERANCE)) {
                    routeFinished = false; break;
                }
            }
            robot.stop();
            while (opModeIsActive()) {
                if (robot.localizer != null) robot.localizer.update();
                telemetry.addData("Park path completed", routeFinished);
                if (robot.localizer != null) telemetry.addData("Current estimated pose", robot.localizer.pose());
                telemetry.update(); idle();
            }
        } finally { robot.stop(); }
    }
}
