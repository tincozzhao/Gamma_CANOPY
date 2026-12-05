package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.api.Paths;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import org.firstinspires.ftc.teamcode.pedro.LeaveParkRoute.Alliance;

/**
 * Shared route definition for Shoot Two + Park autonomous routines.
 */
public final class ShootParkRoute {
    public static final double SEGMENT_TIMEOUT = 8.0;

    public static final double SHOOT_POSITION_TOLERANCE = 1.5;
    public static final double SHOOT_HEADING_TOLERANCE = Math.toRadians(5);
    public static final double SHOOT_MAX_LINEAR_SPEED = 1.0;
    public static final double SHOOT_MAX_ANGULAR_SPEED = Math.toRadians(10);

    public static final double OUTBOUND_DEADLINE = 12.0;
    public static final double MIN_SHOOT_WINDOW = 3.0;
    public static final double POWERED_AUTO_DEADLINE = 25.0;

    private ShootParkRoute() {}

    public static Pose[] outboundPoses(Alliance alliance) {
        Pose[] red = new Pose[] {
            new Pose(9.0, 129.5, 0.0),
            new Pose(20.62, 128.42, 0.0),
            new Pose(45.0, 115.0, 0.0),
            new Pose(56.0, 114.0, 0.0)
        };
        if (alliance == Alliance.RED) return red;
        Pose[] blue = new Pose[red.length];
        for (int i = 0; i < red.length; i++) {
            blue[i] = new Pose(LeaveParkRoute.FIELD_SIZE - red[i].x(), LeaveParkRoute.FIELD_SIZE - red[i].y(), Math.PI);
        }
        return blue;
    }

    public static Pose[] returnPoses(Alliance alliance) {
        Pose[] outbound = outboundPoses(alliance);
        Pose[] parkPoses = LeaveParkRoute.poses(alliance);
        return new Pose[] {
            outbound[3],
            outbound[2],
            parkPoses[2],
            parkPoses[3]
        };
    }

    public static Path[] paths(Pose[] poses) {
        Path[] pathList = new Path[poses.length - 1];
        for (int i = 0; i < pathList.length; i++) {
            pathList[i] = Paths.line(poses[i], poses[i + 1]).constant(poses[i].heading());
        }
        return pathList;
    }

    public static double shootingDeadline(double arrivalTime, Alliance alliance) {
        return Math.min(arrivalTime + 6.0, 18.0);
    }

    public static double parkPositionTolerance(Alliance alliance) {
        return LeaveParkRoute.POSITION_TOLERANCE;
    }

    public static double parkHeadingTolerance(Alliance alliance) {
        return LeaveParkRoute.HEADING_TOLERANCE;
    }
}
