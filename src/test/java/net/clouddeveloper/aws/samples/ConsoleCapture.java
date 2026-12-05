package net.clouddeveloper.aws.samples;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** The samples report through System.out and System.err; this captures both while an action runs. */
public final class ConsoleCapture {

	public record Output(String out, String err) {
	}

	public interface Action {
		void run() throws Exception;
	}

	private ConsoleCapture() {
	}

	public static Output capture(Action action) throws Exception {
		PrintStream originalOut = System.out;
		PrintStream originalErr = System.err;
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ByteArrayOutputStream err = new ByteArrayOutputStream();
		System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
		System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
		try {
			action.run();
		} finally {
			System.setOut(originalOut);
			System.setErr(originalErr);
		}
		return new Output(out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
	}
}
