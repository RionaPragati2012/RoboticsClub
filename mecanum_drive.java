package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Robot Centric Mecanum")
public class RobotCentricMecanum extends LinearOpMode {

    @Override
    public void runOpMode() {
        // 1. Hardware Mapping (Make sure these exact names are in your Robot Controller config)
        DcMotor frontLeft = hardwareMap.dcMotor.get("front_left");
        DcMotor backLeft = hardwareMap.dcMotor.get("back_left");
        DcMotor frontRight = hardwareMap.dcMotor.get("front_right");
        DcMotor backRight = hardwareMap.dcMotor.get("back_right");

        // 2. Motor Directions (Reverse the left side so pushing forward moves all wheels forward)
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);

        // 3. Brake when joysticks are released so the robot stops cleanly
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Initialized - Ready to Drive");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Read joystick values
            double y = -gamepad1.left_stick_y;       // Forward / Backward (Left Stick Up/Down)
            double x = gamepad1.left_stick_x * 1.1;  // Horizontal Strafe (Left Stick Left/Right)
            double rx = gamepad1.right_stick_x;      // Spin / Rotate (Right Stick Left/Right)

            // Keep motor powers within the valid -1.0 to 1.0 range
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            // Send power to the motors
            frontLeft.setPower(frontLeftPower);
            backLeft.setPower(backLeftPower);
            frontRight.setPower(frontRightPower);
            backRight.setPower(backRightPower);

            // Show live motor power on Driver Station screen for easy testing
            telemetry.addData("Forward/Back (Y)", "%.2f", y);
            telemetry.addData("Horizontal Strafe (X)", "%.2f", x);
            telemetry.addData("Rotation (RX)", "%.2f", rx);
            telemetry.update();
        }
    }
}
