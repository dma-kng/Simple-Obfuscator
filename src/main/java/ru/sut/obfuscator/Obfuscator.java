package ru.sut.obfuscator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.obfuscator.analysis.ProjectSymbols;
import ru.sut.obfuscator.analysis.SymbolCollector;
import ru.sut.obfuscator.cli.CommandLineOptions;
import ru.sut.obfuscator.io.MappingWriter;
import ru.sut.obfuscator.io.ObfuscatedFileWriter;
import ru.sut.obfuscator.io.SourceFileCollector;
import ru.sut.obfuscator.naming.NameGenerator;
import ru.sut.obfuscator.naming.RenameMapping;
import ru.sut.obfuscator.parsing.SourceParser;
import ru.sut.obfuscator.parsing.SourceUnit;
import ru.sut.obfuscator.rename.RenamePlan;
import ru.sut.obfuscator.rename.RenamePlanner;

import java.nio.file.Path;
import java.util.List;

/**
 * Обфускатор: связывает этапы чтения, анализа, переименования и записи.
 */
public class Obfuscator {

    private static final Logger LOG = LogManager.getLogger(Obfuscator.class);

    private final SourceFileCollector fileCollector = new SourceFileCollector();
    private final SourceParser parser = new SourceParser();
    private final MappingWriter mappingWriter = new MappingWriter();

    /**
     * Выполняет обфускацию по параметрам командной строки.
     *
     * @param options параметры запуска
     * @return итог работы
     * @throws ObfuscationException при любой ошибке обработки
     */
    public ObfuscationResult run(CommandLineOptions options) throws ObfuscationException {
        List<Path> files = fileCollector.collect(options.getInputs());
        List<SourceUnit> units = parser.parse(files);
        ProjectSymbols symbols = new SymbolCollector().collect(units);
        RenameMapping mapping = RenameMapping.build(symbols, new NameGenerator(symbols.getUsedIdentifiers()));
        RenamePlan plan = new RenamePlanner(symbols, mapping).plan(units);
        plan.apply();
        LOG.info("Переименовано вхождений имён: {}", plan.size());
        Path output = options.getOutputDirectory().toAbsolutePath().normalize();
        List<Path> written = new ObfuscatedFileWriter(options.isKeepComments()).write(units, output);
        Path mappingFile = mappingWriter.write(mapping, output);
        LOG.info("Таблица соответствия имён: {}", mappingFile);
        return new ObfuscationResult(written, mapping, plan.size());
    }
}
