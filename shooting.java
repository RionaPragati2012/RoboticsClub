package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Mecanum + Button Shooter")
public class RobotCentricMecanumWithButtonShooter extends LinearOpMode {

    @Override
    public void runOpMode() {
        // 1. Drive Motors
        DcMotor frontLeft = hardwareMap.dcMotor.get("front_left");
        DcMotor backLeft = hardwareMap.dcMotor.get("back_left");
        DcMotor frontRight = hardwareMap.dcMotor.get("front_right");
        DcMotor backRight = hardwareMap.dcMotor.get("back_right");

        // 2. Intake / Ramp Roller Motor (AndyMark am-5185b)
        DcMotor intakeShooter = hardwareMap.dcMotor.get("intake_shooter");

        // 3. Motor Directions
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeShooter.setDirection(DcMotorSimple.Direction.FORWARD);

        // 4. Zero Power Behavior
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.COAST);

        intakeShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Toggle tracking variables
        boolean rollerOn = false;
        boolean lastButtonA = false;

        telemetry.addData("Status", "Initialized - Press Play");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // --- MECANUM DRIVE ---
            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x * 1.1;
            double rx = gamepad1.right_stick_x;

            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            frontLeft.setPower((y + x + rx) / denominator);
            backLeft.setPower((y - x + rx) / denominator);
            frontRight.setPower((y - x - rx) / denominator);
            backRight.setPower((y + x - rx) / denominator);

            // --- BUTTON TOGGLE FOR ROLLERS ---
            boolean currentButtonA = gamepad1.a;
            
            // Detect a fresh button press (so holding it doesn't flicker on/off)
            if (currentButtonA && !lastButtonA) {
                rollerOn = !rollerOn; // Flip between ON and OFF
            }
            lastButtonA = currentButtonA;

            // Set motor power
            if (gamepad1.b) {
                // Hold B to reverse rollers and spit out jammed balls
                rollerOn = false;
                intakeShooter.setPower(-1.0);
            } else if (rollerOn) {
                // Rollers stay ON at full speed (change 1.0 to 0.7 if too fast)
                intakeShooter.setPower(1.0);
            } else {
                intakeShooter.setPower(0.0);
            }

            // --- TELEMETRY ---
            telemetry.addData("Rollers Status", rollerOn ? "ON (Shooting)" : "OFF");
            telemetry.update();
        }
    }
}
