package comics.commands;

import cli.annotations.Command;
import cli.annotations.Parameter;
import cli.annotations.Run;
import comics.logic.ComicFileNamesService;
import lombok.Setter;

import java.nio.file.Path;
import java.util.Optional;

import static comics.logic.ComicFileNamesService.Run.DRY_RUN;
import static comics.logic.ComicFileNamesService.Run.LIVE_RUN;

@Setter
@Command(
        command="rename",
        description="Renames files in cwd by applying a regular expression and a replacement string",
        // jline hack
        jvmArgs = "--enable-native-access=ALL-UNNAMED"
)
public class RenameCommand {

    enum RenameType {
        FILES, DIRECTORIES
    }

    @Parameter(
        description = "Regular expression to be found and replaced in the file names.",
        longName = "pattern",
        mandatory = true
    )
    private String pattern;

    @Parameter(
        description = "Replacement string that will be inserted instead of the search pattern in each file name.  If not set, it will just remove the search pattern from the file names.",
        longName = "replace-with"
    )
    private String replaceWith = "";

    @Parameter(
        description = "If set, it will just simulate the run and report what would have been the results.",
        longName = "dry-run"
    )
    private Boolean dryRun = false;

    @Parameter(
        description = "Should the command rename files or directories? Default: FILES.",
        longName = "renameType"
    )
    private RenameType renameType = RenameType.FILES;

    @Run
    public int run(Path cwd) throws Exception {
        var service = new ComicFileNamesService();
        if (dryRun) {
            System.out.println(
                """
                ====================================================================================
                DRY RUN
                ====================================================================================
                """
            );
        }
        if (RenameType.FILES == renameType) service.renameFiles(
                cwd.toFile(),
                pattern,
                Optional.of(replaceWith).orElse(""),
                dryRun ? DRY_RUN : LIVE_RUN
            );
        else service.renameDirectories(
                cwd.toFile(),
                pattern,
                Optional.of(replaceWith).orElse(""),
                dryRun ? DRY_RUN : LIVE_RUN
            );
        return 0;
    }
}
