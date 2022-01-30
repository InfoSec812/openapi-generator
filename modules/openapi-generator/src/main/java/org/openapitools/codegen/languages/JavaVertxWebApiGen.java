package org.openapitools.codegen.languages;

import org.openapitools.codegen.CliOption;
import org.openapitools.codegen.CodegenConstants;
import org.openapitools.codegen.CodegenType;
import org.openapitools.codegen.SupportingFile;
import org.openapitools.codegen.meta.GeneratorMetadata;
import org.openapitools.codegen.meta.Stability;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class JavaVertxWebApiGen extends AbstractJavaCodegen {
	
	protected String resourceFolder = "src/main/resources";
	protected String apiVersion = "1.0.0-SNAPSHOT";
	
	public JavaVertxWebApiGen() {
		super();
		
		generatorMetadata = GeneratorMetadata.newBuilder(generatorMetadata)
				.stability(Stability.EXPERIMENTAL)
				.build();
		
		// set the output folder here
		outputFolder = "generated-code" + File.separator + "java-vertx-web-api-service";
		
		modelTemplateFiles.clear();
		modelTemplateFiles.put("model.mustache", ".java");
		
		apiTemplateFiles.clear();
		apiTemplateFiles.put("api.mustache", ".java");
		
		embeddedTemplateDir = templateDir = "JavaVertxWebApiGen";
		
		// Define the available reactivity options. All APIs will be generated differently based on this
		CliOption reactivityLibrary = new CliOption("reactivityLibrary", "The reactivity implementation to use for generated code. Choices include Mutiny, RxJava1, RxJava2, RxJava3, CompletionStage, and Vert.x Futures.");
		Map<String, String> reactivityOptions = new HashMap<>();
		reactivityOptions.put("mutiny", "SmallRye Mutiny with Uni and Multi");
		reactivityOptions.put("rxjava1", "ReactiveX Extensions for Java v1");
		reactivityOptions.put("rxjava2", "ReactiveX Extensions for Java v2");
		reactivityOptions.put("rxjava3", "ReactiveX Extensions for Java v3");
		reactivityOptions.put("vertxFutures", "Native Vert.x Future/ComposableFuture");
		reactivityLibrary.setEnum(reactivityOptions);
		cliOptions.add(reactivityLibrary);
		
		invokerPackage = "org.openapitools.vertxweb.server";
		apiPackage = invokerPackage + ".api";
		modelPackage = invokerPackage + ".model";
		artifactId = "openapi-java-vertx-web-server";
		artifactVersion = apiVersion;
		this.setDateLibrary("java8");
		
		// clioOptions default redefinition need to be updated
		updateOption(CodegenConstants.ARTIFACT_ID, this.getArtifactId());
		updateOption(CodegenConstants.ARTIFACT_VERSION, this.getArtifactVersion());
		updateOption(CodegenConstants.API_PACKAGE, apiPackage);
		updateOption(CodegenConstants.MODEL_PACKAGE, modelPackage);
		updateOption(CodegenConstants.INVOKER_PACKAGE, invokerPackage);
		updateOption(DATE_LIBRARY, this.getDateLibrary());
		
		typeMapping.put("file", "FileUpload");
		
		// Override type mappings to comply with requirements for @DataObject constraints for Vert.x
		typeMapping.put("UUID", "String");
		typeMapping.put("date", "String");
		typeMapping.put("DateTime", "String");
		typeMapping.put("LocalDateTime", "String");
		typeMapping.put("OffsetDateTime", "String");
		typeMapping.put("Date", "String");
		typeMapping.put("LocalDate", "String");
		typeMapping.put("OffsetDate", "String");
	}
	
	public CodegenType getTag() {
		return CodegenType.SERVER;
	}
	
	public String getName() {
		return "java-vertx-web-api-gen";
	}
	
	public String getHelp() {
		return "Generates a Java Vert.x-Web API Server with @WebApiServiceGen proxies and OpenAPIv3 Mappings";
	}
	
	@Override
	public void processOpts() {
		super.processOpts();
		
		apiTestTemplateFiles.clear();
		
		importMapping.remove("JsonCreator");
		importMapping.remove("com.fasterxml.jackson.annotation.JsonProperty");
		importMapping.put("JsonInclude", "com.fasterxml.jackson.annotation.JsonInclude");
		importMapping.put("JsonProperty", "com.fasterxml.jackson.annotation.JsonProperty");
		importMapping.put("JsonValue", "com.fasterxml.jackson.annotation.JsonValue");
		importMapping.put("FileUpload", "io.vertx.ext.web.FileUpload");
		importMapping.put("JsonObject", "io.vertx.core.json.JsonObject");
		
		modelDocTemplateFiles.clear();
		apiDocTemplateFiles.clear();
		
		String sourcePackageFolder = sourceFolder + File.separator + invokerPackage.replace(".", File.separator);
		supportingFiles.clear();
		supportingFiles.add(new SupportingFile("supportFiles/openapi.mustache", resourceFolder, "openapi.yaml"));
		supportingFiles.add(new SupportingFile("supportFiles/HttpServerVerticle.mustache", sourcePackageFolder, "HttpServerVerticle.java"));
		supportingFiles.add(new SupportingFile("supportFiles/pom.mustache", "", "pom.xml"));
		
		supportingFiles.add(new SupportingFile("README.mustache", "", "README.md")
				.doNotOverwrite());
	}
}
