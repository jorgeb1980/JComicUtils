package comics.logic;

import cli.LogUtils;
import lombok.Getter;
import lombok.Setter;
import shell.CommandLauncher;

import java.io.File;
import java.util.Hashtable;
import java.util.Map;
import java.util.Objects;

public class RescaleService {

    public static final String JPEGOPTIM = "jpegoptim";

    public boolean isJPEGOptimAvailable() {
        var command = CommandLauncher.builder().program(JPEGOPTIM).parameter("--help").build();
        var isAvailable = false;
        try {
            var result = command.launch();
            isAvailable = result.getExitCode() == 0;
        } catch (Exception ex) {
            System.err.printf("Issues trying to launch %s --help: %s", JPEGOPTIM, ex.getMessage());
        }
        return isAvailable;
    }

    @Getter
    static class ConversionResult {
        @Setter
        private Integer fileNumber;
        private Integer successfulConversions = 0;
        @Setter
        private Boolean success;
        @Setter
        private String errorMessage;

        public synchronized void addSuccessfulConversion() {
            successfulConversions++;
        }
    }

    public static class SharedState {
        @Getter
        private final Map<File, ConversionResult> results = new Hashtable<>();
        void updateResults(File directory, ConversionResult aResult) {
            results.put(directory, aResult);
        }
    }

    public void convertDirectory(File directory, Long kilobytes, SharedState sharedState) {
        /*var conversionResult = new ConversionResult();
        conversionResult.setFileNumber(Objects.requireNonNull(directory.listFiles()).length);
        sharedState.updateResults(
            directory,
            conversionResult
        );*/
        if (!directory.exists() || !directory.isDirectory()) return;
        for (File file : Objects.requireNonNull(directory.listFiles())) {
            var command = CommandLauncher.builder().
                program(JPEGOPTIM).
                parameter("--size%dk".formatted(kilobytes)).
                parameter(file.getName()).
                cwd(directory).
                build();
            try {
                var result = command.launch();
                if (result.getExitCode() != 0) {
                    LogUtils.getDefaultLogger().finest(result.getErrorOutput());
                }
                //conversionResult.setSuccess(result.getExitCode() == 0);
                //if (result.getExitCode() != 0) conversionResult.setErrorMessage(result.getErrorOutput());
            } catch (Exception e) {
                //conversionResult.setSuccess(false);
                //conversionResult.setErrorMessage(e.getMessage());
                LogUtils.getDefaultLogger().finest(e.getMessage());
            }
        }
    }
}
