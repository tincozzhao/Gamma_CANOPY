package org.firstinspires.ftc.teamcode.pedro;

import org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients;

/**
 * State machine for managing two timed pollen feed attempts during autonomous shooting.
 */
public class TwoPollenFeed {
    public enum State {
        IDLE,
        SPINNING_UP,
        PULSE_1,
        PAUSE_BETWEEN,
        PULSE_2,
        COMPLETE,
        FAILED,
        ABORTED
    }

    public static class Output {
        public State state;
        public boolean shooterOn;
        public boolean gateOpen;
        public boolean intakesOn;
        public int completedFeedPulses;
        public String reason;

        public Output(State state, boolean shooterOn, boolean gateOpen, boolean intakesOn, int completedFeedPulses, String reason) {
            this.state = state;
            this.shooterOn = shooterOn;
            this.gateOpen = gateOpen;
            this.intakesOn = intakesOn;
            this.completedFeedPulses = completedFeedPulses;
            this.reason = reason;
        }

        public boolean terminal() {
            return state == State.COMPLETE || state == State.FAILED || state == State.ABORTED;
        }
    }

    public static final double SPINUP_TIMEOUT = 3.0;
    public static final double PULSE_DURATION = 0.6;
    public static final double INTER_PULSE_PAUSE = 0.5;

    private State state = State.IDLE;
    private double startTime = 0.0;
    private double stateStartTime = 0.0;
    private int completedFeedPulses = 0;
    private String failureReason = "";

    public void start(double currentTimeSeconds) {
        startTime = currentTimeSeconds;
        stateStartTime = currentTimeSeconds;
        state = State.SPINNING_UP;
        completedFeedPulses = 0;
        failureReason = "";
    }

    public Output update(double currentTimeSeconds, double hogbackVelocity, boolean aimStable) {
        double elapsedInState = currentTimeSeconds - stateStartTime;
        boolean velocityReady = Math.abs(hogbackVelocity) >= Math.abs(BotCoefficients.AUTO_MIN_VELOCITY);

        switch (state) {
            case SPINNING_UP:
                if (aimStable && velocityReady) {
                    state = State.PULSE_1;
                    stateStartTime = currentTimeSeconds;
                } else if (elapsedInState > SPINUP_TIMEOUT) {
                    state = State.FAILED;
                    failureReason = "Shooter spin-up / aim settle timeout";
                }
                break;

            case PULSE_1:
                if (elapsedInState >= PULSE_DURATION) {
                    completedFeedPulses = 1;
                    state = State.PAUSE_BETWEEN;
                    stateStartTime = currentTimeSeconds;
                }
                break;

            case PAUSE_BETWEEN:
                if (elapsedInState >= INTER_PULSE_PAUSE && velocityReady && aimStable) {
                    state = State.PULSE_2;
                    stateStartTime = currentTimeSeconds;
                } else if (elapsedInState > SPINUP_TIMEOUT) {
                    state = State.PULSE_2;
                    stateStartTime = currentTimeSeconds;
                }
                break;

            case PULSE_2:
                if (elapsedInState >= PULSE_DURATION) {
                    completedFeedPulses = 2;
                    state = State.COMPLETE;
                    stateStartTime = currentTimeSeconds;
                }
                break;

            default:
                break;
        }

        boolean shooterOn = (state == State.SPINNING_UP || state == State.PULSE_1 || state == State.PAUSE_BETWEEN || state == State.PULSE_2);
        boolean gateOpen = (state == State.PULSE_1 || state == State.PULSE_2);
        boolean intakesOn = (state == State.PULSE_1 || state == State.PULSE_2);

        return new Output(state, shooterOn, gateOpen, intakesOn, completedFeedPulses, failureReason);
    }

    public void abort(String reason) {
        state = State.ABORTED;
        failureReason = reason;
    }
}
