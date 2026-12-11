package org.firstinspires.ftc.teamcode.robot.subsystem.sample;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.Subsystem;

public class ToggleCRServo extends Subsystem {
    private final CRServo servo;
    private boolean isRunning;

    public ToggleCRServo(Robot robot, CRServo servo) {
        super(robot);
        this.servo = servo;
        isRunning = false;
    }

    public void toggle(){
        servo.setPower(isRunning ? 1 : 0);
        isRunning = !isRunning;
    }
    public void setRunning(boolean on){
        servo.setPower(on ? 1 : 0);
    }
}
