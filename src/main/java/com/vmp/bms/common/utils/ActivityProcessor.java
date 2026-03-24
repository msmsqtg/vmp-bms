package com.vmp.bms.common.utils;

public class ActivityProcessor {
    /**
     * Determines the activity type based on signSwitch and visitSwitch values.
     *
     * @param signSwitch An integer, 0 or 1. If 1, indicates "Sign-in".
     * @param visitSwitch An integer, 0 or 1. If 1, indicates "Visit".
     * @return "签到" if signSwitch is 1, "拜访" if visitSwitch is 1.
     * @throws IllegalArgumentException if both signSwitch and visitSwitch are 1,
     * or if their values are not 0 or 1.
     */
    public String getActivityType(int signSwitch, int visitSwitch) {
        // Validate inputs are 0 or 1
        if (!((signSwitch == 0 || signSwitch == 1) && (visitSwitch == 0 || visitSwitch == 1))) {
            throw new IllegalArgumentException("签到拜访配置值非法");
        }

        // Validate that both cannot be 1 simultaneously
        if (signSwitch == 1 && visitSwitch == 1) {
            throw new IllegalArgumentException("签到拜访配置值异常");
        }

        if (signSwitch == 1) {
            return "sign"; // Sign-in
        } else if (visitSwitch == 1) {
            return "visit"; // Visit
        } else {
            // If both are 0, you might want to return a specific message or null,
            // depending on your application's requirements.
            // For this example, let's return an empty string or consider it an invalid state for an activity.
            return ""; // Or throw an exception if no activity is expected when both are 0
        }
    }
}
