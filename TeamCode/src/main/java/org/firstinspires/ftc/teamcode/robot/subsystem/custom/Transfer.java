package org.firstinspires.ftc.teamcode.robot.subsystem.custom;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.Subsystem;

public class Transfer extends Subsystem {
    private final Servo servo;
    private final ColorSensor sensor1/*, sensor2*/;
    private final BallType[] queue = new BallType[3];
    private double servoPos;
    private boolean sensorActive;
    private ElapsedTime rotateTimer = new ElapsedTime();


    public Transfer(Robot robot, Servo servo, ColorSensor sensor1/*, ColorSensor sensor2*/){
        super(robot);
        this.servo = servo;
        this.sensor1 = sensor1;
        //this.sensor2 = sensor2;
        rotateTimer.reset();
    }
    public BallType getTypeAtIndex(int index){
        return queue[index];
    }

    public void updateSensor(){
        if(sensor1.isBall()) queue[0] = sensor1.getBall();
    }

    public void incrementTransfer(){
        sensorActive = false;
        rotateTimer.reset();
        queue[2] = queue[1];
        queue[1] = queue[0];
        queue[0] = null;
        servo.setPosition(servoPos += 0.0480);
        alternateShooter();
    }
    public void decrementTransfer(){
        queue[0] = queue[1];
        queue[1] = queue[2];
        queue[2] = null;
        servo.setPosition(servoPos -= 0.0480);
    }
    public void toggleSensor(){sensorActive = !sensorActive;}

    public void alternateShooter(){
        //Robot.shooter.setSize(queue[2]); uncomment when shooter is added
    }

    public void reload(){
        servoPos = 0;
        servo.setPosition(servoPos);
    }

    @Override
    public void init(){
        servoPos = 0;
        queue[0] = null;
        queue[1] = null;
        queue[2] = null;
        sensorActive = false;
    }
    @Override
    public void start(){
        servo.setPosition(servoPos);
    }
    @Override
    public void loop(){
        if (sensorActive) updateSensor();
        else if (rotateTimer.seconds() >= 0.4) sensorActive = true;
        addToTelemetry("Position 0", queue[0]);
        addToTelemetry("Position 1", queue[1]);
        addToTelemetry("Position 2", queue[2]);
        addToTelemetry("Sensor Active", sensorActive);
        addToTelemetry("Transfer Servo Position", servoPos);
    }
}