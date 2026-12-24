package api;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.enterprise.context.Dependent;

import dyntabs.ai.annotation.EasyTool;

/**
 * A tiny set of demo "tools" the agent path is allowed to call, so the Activity tab
 * shows real, multi-step agent work out of the box.
 *
 * <h2>Place in the flow</h2>
 * <pre>
 *   ChatProcessor.runAgent()
 *        → EasyAI.agent().withServices(demoToolService)
 *        → the model decides which method(s) to call to satisfy the task
 *        → each call surfaces as a 'tool_call' Activity row (via the StepListener)
 * </pre>
 *
 * <h2>Why every method carries {@code @EasyTool}</h2>
 *
 * Since 3.0.0 exposure is <b>opt-in per method</b>: only methods annotated with
 * {@code @EasyTool} become callable tools, and everything else on the object stays invisible
 * to the model. Passing a service to {@code withServices(...)} is therefore not enough on its
 * own — a service with no annotations hands the agent <em>nothing</em>, silently.
 *
 * <p>That is the safe default, and it is the reason a helper method you add here is not
 * automatically reachable by the model. If you genuinely want every public method exposed —
 * in a throwaway prototype, never in production — the escape hatch is
 * {@code withAllPublicMethodsAsServices(...)} on the builder.</p>
 *
 * <p>The description inside {@code @EasyTool} is what the model reads when it decides
 * <em>which</em> method fits the task, so write it for a reader who cannot see the code.
 * Parameter names matter too: the {@code -parameters} compiler flag, already set in pom.xml,
 * keeps them from becoming {@code arg0}, {@code arg1}. Every method returns a {@code String}
 * so the result is directly usable by the model and readable in the timeline.</p>
 *
 * Replace or extend these with your own services to make the agent do real work.
 *
 * Deliberately {@code @Dependent} (not a normal scope): EasyAI/LangChain4j inspect this
 * object's methods reflectively to discover tools, and a normal-scoped CDI client proxy
 * could hide parameter names ({@code -parameters}) and confuse tool discovery. {@code @Dependent}
 * injects the real instance, not a proxy.
 */
@Dependent
public class DemoToolService {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Returns the current server date and time. The agent calls this for questions
     * like "what time is it?".
     *
     * @return the current date-time formatted as {@code yyyy-MM-dd HH:mm:ss}
     */
    @EasyTool("Returns the current server date and time, formatted as yyyy-MM-dd HH:mm:ss.")
    public String getCurrentDateTime() {
        return LocalDateTime.now().format(FMT);
    }

    /**
     * Adds two numbers. The agent calls this for simple arithmetic in a task.
     *
     * @param a the first addend
     * @param b the second addend
     * @return the sum, as a string
     */
    @EasyTool("Adds two numbers and returns the sum.")
    public String add(double a, double b) {
        return String.valueOf(a + b);
    }

    /**
     * Canned weather lookup for a city (demo only — returns a fixed answer, no real API).
     * Shows how a tool that takes a string argument appears in the Activity timeline.
     *
     * @param city the city name supplied by the model
     * @return a short, fixed weather description for that city
     */
    @EasyTool("Returns the current weather for a city. Demo data only, not a real forecast.")
    public String getWeather(String city) {
        return "Sunny, 24°C in " + city + " (demo data).";
    }
}
