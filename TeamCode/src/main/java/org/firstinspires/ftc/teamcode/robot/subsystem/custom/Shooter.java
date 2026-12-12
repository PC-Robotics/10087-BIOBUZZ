package org.firstinspires.ftc.teamcode.robot.subsystem.custom;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.Subsystem;
import org.firstinspires.ftc.teamcode.robot.subsystem.sample.ToggleServo;

import static org.firstinspires.ftc.teamcode.constants.HardwareConstants.FLYWHEEL_TARGET_VELOCITY;
import static org.firstinspires.ftc.teamcode.constants.HardwareConstants.INTAKE_TARGET_VELOCITY;
import static org.firstinspires.ftc.teamcode.constants.HardwareConstants.NECTAR_VELOCITY;
import static org.firstinspires.ftc.teamcode.constants.HardwareConstants.POLLEN_VELOCITY;

/*
 * This class handles everything related to the two continuous rotation servos on the front of the
 * robot that spin intake wheels to suck in the artifacts.
 */
public class Shooter extends Subsystem {
    /*
     * Boolean to keep track of if the intakes are running
     */
    private boolean shooterRunning;
    final private DcMotorEx motor;
    private ToggleServo alternator;
    /*
     * Constructing intakes with parent class
     */
    public Shooter(Robot robot, DcMotorEx motor, ToggleServo alternator) {
        super(robot);
        this.motor = motor;
        this.alternator = alternator;
    }
    /*
     * Returns true or false depending on if the intakes are running.
     */
    public boolean shooterRunning(){
        return shooterRunning;
    }
    /*
     * Method for activating / deactivating the intakes.
     */
    public void setShooterRunning(boolean on){
        shooterRunning = on;
        if (on) {
            motor.setVelocity(FLYWHEEL_TARGET_VELOCITY);
        } else {
            motor.setVelocity(0);
        }
    }
    /*
     * Method for toggling the intakes to whatever they aren't currently set to. If this is being
     * called from a teleop, use gamepad.buttonWasPressed() rather than gamepad.button, as one
     * button press will last multiple frames and immediately toggle off the motors.
     */
    public void toggleShooter(){
        setShooterRunning(!shooterRunning());
    }

    public void setSize(BallType type){
        switch (type) {
            case POLLEN:
                alternator.setPos(ToggleServo.Position.EXTENDED);
                break;
            case NECTAR:
                alternator.setPos(ToggleServo.Position.RETRACTED);
                break;
        }
    }
    /*
     * Initializing the flywheel state to off
     * Setting motor mode
     */
    public void shoot(){
        BallType nextBall = robot.transfer.getTypeAtIndex(2);
        if (nextBall==null) nextBall = BallType.POLLEN;
        int targetVelocity;
        switch (nextBall){
            case NECTAR:
                targetVelocity = NECTAR_VELOCITY;
                break;
            default:
                targetVelocity = POLLEN_VELOCITY;
                break;
        }
        if (motor.getVelocity() > targetVelocity - 150 && motor.getVelocity() < targetVelocity + 150){
            setSize(nextBall);
            robot.transfer.setShooter(true);
            if(nextBall == BallType.POLLEN )robot.transfer.incrementTransfer();
            robot.transfer.setBootsRunning(true);
            robot.transfer.queue[2] = null;
        } else {
            switch (nextBall){
                case NECTAR:
                    motor.setVelocity(NECTAR_VELOCITY);
                    break;
                default:
                    motor.setVelocity(POLLEN_VELOCITY);
                    break;
            }
        }
    }
    @Override
    public void init(){
        shooterRunning = false;
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    @Override
    public void loop(){
        addToTelemetry("Shooter running", shooterRunning);
        addToTelemetry("Flywheel speed",motor.getVelocity());
    }
}
