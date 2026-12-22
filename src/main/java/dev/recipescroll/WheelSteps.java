package dev.recipescroll;

/**
 * Turns wheel movement into single steps: at most one per event, while the small
 * deltas sent by trackpads and smooth-scrolling mice add up to a full step.
 */
final class WheelSteps {
	private double pending;

	/** Returns 1 to go forward (wheel down), -1 to go back (wheel up), or 0 for no step yet. */
	int add(double vertical) {
		if (pending * vertical < 0) {
			pending = 0;
		}

		pending += vertical;

		if (Math.abs(pending) < 0.999) {
			return 0;
		}

		int step = pending > 0 ? -1 : 1;
		pending = 0;
		return step;
	}
}
