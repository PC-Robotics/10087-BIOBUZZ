package org.firstinspires.ftc.teamcode.robot.subsystem.sample;

import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.Subsystem;

/** This class provides a framework for servos that switch in between two positions.
 */
public class ToggleServo extends Subsystem {
    public enum Position{EXTENDED, RETRACTED}
    private final Servo servo;
    public double retracted, extended;
    private boolean isExtended; // true is extended, false is retracted

    /** Constructs ToggleServo
     * @param servo Servo to be used
     * @param retractedPos Retracted position of servo
     * @param extendedPos Extended position of servo
     */
    public ToggleServo(Robot robot, Servo servo, double retractedPos, double extendedPos) {
        super(robot);
        this.servo = servo;
        retracted = retractedPos;
        extended = extendedPos;
    }
    /** Toggles the servo between its two positions
     */
    public void toggle(){
        if (isExtended) {
            servo.setPosition(retracted);
        } else {
            servo.setPosition(extended);
        }
        isExtended = !isExtended;
    }

    /** Sets the servo to either the extended or retracted position using the Position enum.
     * @param pos position to set servo to (RETRACTED/EXTENDED)
     */
    public void setPos(Position pos){
        switch (pos){
            case EXTENDED:
                servo.setPosition(extended);
                break;
            case RETRACTED:
                servo.setPosition(retracted);
                break;
        }
    }
    /** Increments / decrements servo, for use in testing positions.
     * @param incrementation amount to increment servo (+/-)
     */
    public void increment(double incrementation){
        servo.setPosition(servo.getPosition()+incrementation);
        addToTelemetry("Servo position", servo.getPosition());
    }
    // Initializing / Starting with servo retracted.
    @Override
    public void init(){
        isExtended = false;
    }
    @Override
    public void start(){
        servo.setPosition(retracted);
    }
}