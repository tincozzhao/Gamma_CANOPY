package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.api.Paths;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

/**
 * Shared route definition and footprint math for Leave + Park autonomous routines.
 */
public final class LeaveParkRoute {
    public enum Alliance {
        RED, BLUE
    }

    public static final double POSITION_TOLERANCE = 1.5;
    public static final double HEADING_TOLERANCE = Math.toRadians(5);
    public static final double FIELD_SIZE = 141.5;

    public static final double DEFAULT_ROBOT_LENGTH = 18.0;
    public static final double DEFAULT_ROBOT_WIDTH = 18.0;
    public static final double MAX_ROBOT_DIMENSION = 18.0;

    private LeaveParkRoute() {}

    public static Pose[] poses(Alliance alliance) {
        return poses(alliance, DEFAULT_ROBOT_LENGTH, DEFAULT_ROBOT_WIDTH);
    }

    public static Pose[] poses(Alliance alliance, double length, double width) {
        if (length > MAX_ROBOT_DIMENSION || width > MAX_ROBOT_DIMENSION || length <= 0 || width <= 0) {
            throw new IllegalArgumentException("Robot footprint (" + length + "x" + width + ") exceeds maximum limit of " + MAX_ROBOT_DIMENSION + " inches");
        }
        Pose[] redPoses = new Pose[] {
            new Pose(length / 2.0, 129.5, 0.0),
            new Pose(20.62, 128.42, 0.0),
            new Pose(19.15, 115.18, 0.0),
            new Pose(6.0 + length / 2.0, 114.16, 0.0)
        };

        if (alliance == Alliance.RED) {
            return redPoses;
        }

        Pose[] bluePoses = new Pose[redPoses.length];
        for (int i = 0; i < redPoses.length; i++) {
            bluePoses[i] = new Pose(FIELD_SIZE - redPoses[i].x(), FIELD_SIZE - redPoses[i].y(), Math.PI);
        }
        return bluePoses;
    }

    public static Path[] paths(Alliance alliance) {
        return paths(poses(alliance));
    }

    public static Path[] paths(Alliance alliance, double length, double width) {
        return paths(poses(alliance, length, width));
    }

    public static Path[] paths(Pose[] poses) {
        Path[] pathList = new Path[poses.length - 1];
        for (int i = 0; i < pathList.length; i++) {
            pathList[i] = Paths.line(poses[i], poses[i + 1]).constant(poses[i].heading());
        }
        return pathList;
    }
}
