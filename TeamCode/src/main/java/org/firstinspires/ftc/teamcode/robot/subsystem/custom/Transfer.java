package org.firstinspires.ftc.teamcode.robot.subsystem.custom;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.Subsystem;
import org.firstinspires.ftc.teamcode.robot.subsystem.sample.ToggleCRServo;

public class Transfer extends Subsystem {
    private final Servo servo;
    private final ColorSensor sensor1, sensor2;
    private final ToggleCRServo servo1,servo2;
    private final BallType[] queue = new BallType[3];
    private double servoPos;
    private boolean sensorActive;
    private final ElapsedTime timer = new ElapsedTime();
    private double ballDetectTime = -1;


    public Transfer(Robot robot, Servo servo, ColorSensor sensor1, ColorSensor sensor2, ToggleCRServo servo1, ToggleCRServo servo2){
        super(robot);
        this.servo = servo;
        this.sensor1 = sensor1;
        this.sensor2 = sensor2;
        timer.reset();
        this.servo1 = servo1;
        this.servo2 = servo2;
    }
    public BallType getTypeAtIndex(int index){
        return queue[index];
    }

    public void updateSensor(){
        if(sensor1.isBall() || sensor2.isBall()) queue[0] = sensor1.getBall();
    }

    public void incrementTransfer(){
        sensorActive = false;
        timer.reset();
        queue[2] = queue[1];
        queue[1] = queue[0];
        queue[0] = null;
        servo.setPosition(servoPos += 0.0480);
        if(isEmpty()) reload();
        alternateShooter();

        setServos(queue[2] != null);
    }
    public void decrementTransfer(){
        queue[0] = queue[1];
        queue[1] = queue[2];
        queue[2] = null;
        servo.setPosition(servoPos -= 0.0480);
    }
    public void toggleSensor(){
        sensorActive = !sensorActive;
    }
    public void toggleServos(){
        servo1.toggle();
        servo2.toggle();
    }
    public void setServos(boolean on){
        servo1.setRunning(on);
        servo2.setRunning(on);
    }

    public void alternateShooter(){
        if(queue[2] != null) robot.shooter.setSize(queue[2]);
    }

    public void reload(){
        servoPos = 0;
        servo.setPosition(servoPos);
    }

    public boolean isEmpty(){
        return queue[0] == null && queue[1] == null && queue[2] == null;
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
        sensorActive = true;
    }
    @Override
    public void loop(){
        //if ball is detected rotate the transfer after 0.2 seconds
        if (sensorActive) {
            updateSensor();
            if (sensor1.isBall() || sensor2.isBall())
                if (ballDetectTime < 0) {
                    ballDetectTime = timer.seconds();
                } else if (timer.seconds() - ballDetectTime >= 0.2){
                    incrementTransfer();
                    ballDetectTime = -1;
                }
        }
        //reactivates the sensor 0.4 after incrementing transfer
        else if (timer.seconds() >= 0.4)
            sensorActive = true;

        addToTelemetry("Position 0", queue[0]);
        addToTelemetry("Position 1", queue[1]);
        addToTelemetry("Position 2", queue[2]);
        addToTelemetry("Sensor Active", sensorActive);
        addToTelemetry("Transfer Servo Position", servoPos);
    }
}