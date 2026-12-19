package comics.commands;

import cli.annotations.Command;
import cli.annotations.Parameter;
import cli.annotations.Run;
import comics.logic.ComicFileNamesService;
import lombok.Setter;

import java.nio.file.Path;

import static comics.logic.ComicFileNamesService.Run.DRY_RUN;
import static comics.logic.ComicFileNamesService.Run.LIVE_RUN;
import static comics.utils.Utils.reportDryRun;

@Setter
@Command(
    command = "normalize",
    description="Normalizes file names in current folder.",
    // jline hack
    jvmArgs = "--enable-native-access=ALL-UNNAMED"
)
public class NormalizeCommand {

    @Parameter(
        description = "If set, it will just simulate the run and report what would have been the results.",
        longName = "dry-run"
    )
    private Boolean dryRun = false;

    @Run
    public int run(Path cwd) throws Exception {
        var service = new ComicFileNamesService();
        if (dryRun) reportDryRun();
        service.normalizeFiles(cwd.toFile(), dryRun ? DRY_RUN : LIVE_RUN);
        return 0;
    }
}
