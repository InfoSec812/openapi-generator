package org.openapitools.codegen.java.vertx;

import io.swagger.parser.OpenAPIParser;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.parser.core.models.ParseOptions;
import org.openapitools.codegen.*;
import org.openapitools.codegen.config.CodegenConfigurator;
import org.openapitools.codegen.java.jaxrs.JavaJaxrsBaseTest;
import org.openapitools.codegen.languages.AbstractJavaJAXRSServerCodegen;
import org.openapitools.codegen.languages.JavaClientCodegen;
import org.openapitools.codegen.languages.JavaJAXRSSpecServerCodegen;
import org.openapitools.codegen.languages.JavaVertxWebApiGen;
import org.openapitools.codegen.languages.features.CXFServerFeatures;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.openapitools.codegen.TestUtils.assertFileContains;
import static org.openapitools.codegen.TestUtils.validateJavaSourceFiles;
import static org.openapitools.codegen.languages.AbstractJavaCodegen.JAVA8_MODE;
import static org.openapitools.codegen.languages.AbstractJavaJAXRSServerCodegen.USE_TAGS;
import static org.openapitools.codegen.languages.JavaJAXRSSpecServerCodegen.*;
import static org.testng.Assert.assertTrue;

/**
 * Unit-Test for {@link JavaJAXRSSpecServerCodegen}.
 *
 * @author attrobit
 */
public class JavaVertxWebApiGenTest {
    
    JavaVertxWebApiGen codegen;

    @BeforeMethod
    public void before() {
        codegen = new JavaVertxWebApiGen();
    }

    @Test
    public void testInitialConfigValues() throws Exception {
        codegen.processOpts();

        OpenAPI openAPI = new OpenAPI();
        openAPI.addServersItem(new Server().url("https://api.abcde.xy:8082/v2"));
        codegen.preprocessOpenAPI(openAPI);

        Assert.assertEquals(codegen.additionalProperties().get(CodegenConstants.HIDE_GENERATION_TIMESTAMP), Boolean.FALSE);
        Assert.assertEquals(codegen.isHideGenerationTimestamp(), false);
        Assert.assertEquals(codegen.modelPackage(), "org.openapitools.vertx.server.model");
        Assert.assertEquals(codegen.additionalProperties().get(CodegenConstants.MODEL_PACKAGE), "org.openapitools.vertx.server.model");
        Assert.assertEquals(codegen.apiPackage(), "org.openapitools.vertx.server.api");
        Assert.assertEquals(codegen.additionalProperties().get(CodegenConstants.API_PACKAGE), "org.openapitools.vertx.server.api");
        Assert.assertEquals(codegen.getInvokerPackage(), "org.openapitools.vertx.server");
        Assert.assertEquals(codegen.additionalProperties().get(CodegenConstants.INVOKER_PACKAGE), "org.openapitools.vertx.server");
    }

    @Test
    public void testSettersForConfigValues() throws Exception {
        codegen.setHideGenerationTimestamp(true);
        codegen.setModelPackage("xx.yyyyyyyy.model");
        codegen.setApiPackage("xx.yyyyyyyy.api");
        codegen.setInvokerPackage("xx.yyyyyyyy.invoker");
        codegen.processOpts();

        Assert.assertEquals(codegen.additionalProperties().get(CodegenConstants.HIDE_GENERATION_TIMESTAMP), Boolean.TRUE);
        Assert.assertEquals(codegen.isHideGenerationTimestamp(), true);
        Assert.assertEquals(codegen.modelPackage(), "xx.yyyyyyyy.model");
        Assert.assertEquals(codegen.additionalProperties().get(CodegenConstants.MODEL_PACKAGE), "xx.yyyyyyyy.model");
        Assert.assertEquals(codegen.apiPackage(), "xx.yyyyyyyy.api");
        Assert.assertEquals(codegen.additionalProperties().get(CodegenConstants.API_PACKAGE), "xx.yyyyyyyy.api");
        Assert.assertEquals(codegen.getInvokerPackage(), "xx.yyyyyyyy.invoker");
        Assert.assertEquals(codegen.additionalProperties().get(CodegenConstants.INVOKER_PACKAGE), "xx.yyyyyyyy.invoker");
    }
    
    @Test
    public void testGenerateApiWithMutiny() throws Exception {
        Map<String, Object> properties = new HashMap<>();
        properties.put("reactivityLibrary", JavaVertxWebApiGen.MUTINY);
        properties.put("modelPackage", "xx.yyyyyy.model");
        properties.put("apiPackage", "xx.yyyyyy.api");
        properties.put("invokerPackage", "xx.yyyyyy");
        
        File output = Files.createTempDirectory("test").toFile();
    
        final CodegenConfigurator configurator = new CodegenConfigurator()
            .setGeneratorName("java-vertx-web-api-gen")
            .setAdditionalProperties(properties)
            .setInputSpec("src/test/resources/3_0/petstore_oas3_test.yaml")
            .setOutputDir(output.getAbsolutePath().replace("\\", "/"));
    
        final ClientOptInput clientOptInput = configurator.toClientOptInput();
        DefaultGenerator generator = new DefaultGenerator(false);
        List<File> files = generator.opts(clientOptInput).generate();
    
        validateJavaSourceFiles(files);
    
        TestUtils.ensureContainsFile(files, output, "src/main/resources/openapi.yaml");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/api/UserApi.java");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/api/PetApi.java");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/api/StoreApi.java");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/api/UserApiImpl.java");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/api/PetApiImpl.java");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/api/StoreApiImpl.java");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/model/User.java");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/model/Category.java");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/model/Pet.java");
        TestUtils.ensureContainsFile(files, output, "target/generated-sources/oasGenerator/xx/yyyyyy/model/Tag.java");
    
        output.delete();
    }
}
