package org.openapitools.codegen.languages;

import io.swagger.v3.oas.models.media.Schema;
import org.apache.commons.lang3.BooleanUtils;
import org.openapitools.codegen.*;
import org.openapitools.codegen.meta.GeneratorMetadata;
import org.openapitools.codegen.meta.Stability;
import org.openapitools.codegen.utils.ModelUtils;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

public class JavaVertxWebApiGen extends AbstractJavaCodegen {
	
	public static final String MUTINY = "mutiny";
	public static final String RX_JAVA_2 = "rxjava2";
	public static final String RX_JAVA_3 = "rxjava3";
	public static final String VERTX_FUTURES = "vertxFutures";
	public static final String EVENT_BUS_ADDR_PREFIX = "eventBusAddrPrefix";
	public static final String IS_MUTINY = "isMutiny";
	public static final String IS_RX_JAVA = "isRxJava";
	public static final String IS_RX_JAVA_2 = "isRxJava2";
	public static final String IS_RX_JAVA_3 = "isRxJava3";
	public static final String IS_VERTX_FUTURES = "isVertxFutures";
	
	protected String resourceFolder = "src/main/resources";
	protected String apiVersion = "1.0.0-SNAPSHOT";
	
	public JavaVertxWebApiGen() {
		super();
		
		generatorMetadata = GeneratorMetadata.newBuilder(generatorMetadata)
				.stability(Stability.EXPERIMENTAL)
				.build();
		
		embeddedTemplateDir = templateDir = "JavaVertxWebApiGen";
		
		// set the output folder here
		outputFolder = "generated-code" + File.separator + "java-vertx-web-api-service";
		sourceFolder = "target" + File.separator + "generated-sources" + File.separator + "oasGenerator";
		
		// Define the available reactivity options. All APIs will be generated differently based on this
		CliOption reactivityLibrary = new CliOption("reactivityLibrary", "The reactivity implementation to use for generated code. Choices include Mutiny, RxJava1, RxJava2, RxJava3, CompletionStage, and Vert.x Futures.");
		Map<String, String> reactivityOptions = new HashMap<>();
		reactivityOptions.put(MUTINY, "SmallRye Mutiny with Uni and Multi");
		reactivityOptions.put(RX_JAVA_2, "ReactiveX Extensions for Java v2");
		reactivityOptions.put(RX_JAVA_3, "ReactiveX Extensions for Java v3");
		reactivityOptions.put(VERTX_FUTURES, "Native Vert.x Future/ComposableFuture");
		reactivityLibrary.setEnum(reactivityOptions);
		reactivityLibrary.setDefault(VERTX_FUTURES);
		cliOptions.add(reactivityLibrary);
		
		cliOptions.add(new CliOption(EVENT_BUS_ADDR_PREFIX, "The address part to prepend to the API tag to indicate the event bus address for API service proxies").defaultValue("services"));
		
		invokerPackage = "org.openapitools.vertx.server";
		apiPackage = invokerPackage + ".api";
		modelPackage = invokerPackage + ".model";
		artifactId = "openapi-java-vertx-web-api";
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
	
	@Override
	public CodegenType getTag() {
		return CodegenType.SERVER;
	}
	
	@Override
	public String getName() {
		return "java-vertx-web-api-gen";
	}
	
	@Override
	public String getHelp() {
		return "Generates a Java Vert.x-Web API Server with @WebApiServiceGen proxies and OpenAPIv3 Mappings";
	}
	
	@Override
	public CodegenModel fromModel(String name, Schema model) {
		CodegenModel codegenModel = super.fromModel(name, model);
		codegenModel.imports.remove("ApiModel");
		codegenModel.imports.remove("ApiModelProperty");
		codegenModel.imports.add("JsonProperty");
		codegenModel.imports.add("JsonObject");
		return codegenModel;
	}
	
	@Override
	public void processOpts() {
		super.processOpts();
		
		apiTestTemplateFiles.clear();
		
		importMapping.remove("ApiModel");
		importMapping.remove("ApiModelProperty");
		importMapping.put("JsonInclude", "com.fasterxml.jackson.annotation.JsonInclude");
		importMapping.put("JsonProperty", "com.fasterxml.jackson.annotation.JsonProperty");
		importMapping.put("JsonValue", "com.fasterxml.jackson.annotation.JsonValue");
		importMapping.put("FileUpload", "io.vertx.ext.web.FileUpload");
		importMapping.put("JsonObject", "io.vertx.core.json.JsonObject");
		
		modelDocTemplateFiles.clear();
		apiDocTemplateFiles.clear();
		
		modelTemplateFiles.clear();
		modelTemplateFiles.put("model.mustache", ".java");
		
		apiTemplateFiles.clear();
		apiTemplateFiles.put("api.mustache", "Impl.java");
		apiTemplateFiles.put("apiInterface.mustache", ".java");
		
		String sourcePackageFolder = sourceFolder + File.separator + invokerPackage.replace(".", File.separator);
		String apiPackageFolder = sourceFolder + File.separator + apiPackage.replace(".", File.separator);
		String modelsPackageFolder = sourceFolder + File.separator + modelPackage.replace(".", File.separator);
		supportingFiles.clear();
		supportingFiles.add(new SupportingFile("supportFiles/openapi.mustache", resourceFolder, "openapi.yaml"));
		supportingFiles.add(new SupportingFile("supportFiles/api-package-info.mustache", apiPackageFolder, "package-info.java"));
		supportingFiles.add(new SupportingFile("supportFiles/models-package-info.mustache", modelsPackageFolder, "package-info.java"));
		supportingFiles.add(new SupportingFile("supportFiles/HttpServerVerticle.mustache", sourcePackageFolder, "HttpServerVerticle.java"));
		supportingFiles.add(new SupportingFile("supportFiles/OpenAPILauncher.mustache", sourcePackageFolder, "OpenAPILauncher.java"));
		supportingFiles.add(new SupportingFile("supportFiles/pom.mustache", "", "pom.xml"));
		
		supportingFiles.add(new SupportingFile("README.mustache", "", "README.md")
				.doNotOverwrite());
		
		List<String> verticleImports = new ArrayList<>();
		additionalProperties.put(IS_MUTINY, Boolean.FALSE);
		additionalProperties.put(IS_RX_JAVA, Boolean.FALSE);
		additionalProperties.put(IS_RX_JAVA_2, Boolean.FALSE);
		additionalProperties.put(IS_RX_JAVA_3, Boolean.FALSE);
		additionalProperties.put(IS_VERTX_FUTURES, Boolean.FALSE);
		
		switch ((String)additionalProperties.getOrDefault("reactivityLibrary", VERTX_FUTURES)) {
			case MUTINY:
				additionalProperties.put(IS_MUTINY, Boolean.TRUE);
				verticleImports.addAll(Arrays.asList(
						"io.smallrye.mutiny.vertx.core.AbstractVerticle",
						"io.smallrye.mutiny.Uni",
						"io.vertx.mutiny.core.http.HttpServer",
						"io.vertx.mutiny.ext.web.Router",
						"io.vertx.mutiny.ext.web.handler.CorsHandler",
						"io.vertx.mutiny.ext.web.openapi.RouterBuilder",
						"io.vertx.serviceproxy.ServiceBinder"
				));
				break;
			case RX_JAVA_2:
				additionalProperties.put(IS_RX_JAVA, Boolean.TRUE);
				additionalProperties.put(IS_RX_JAVA_2, Boolean.TRUE);
				verticleImports.addAll(Arrays.asList(
						"io.vertx.reactivex.core.AbstractVerticle",
						"io.reactivex.Completable",
						"io.reactivex.Single",
						"io.vertx.reactivex.core.AbstractVerticle",
						"io.vertx.reactivex.core.http.HttpServer",
						"io.vertx.reactivex.ext.web.Router",
						"io.vertx.reactivex.ext.web.handler.CorsHandler",
						"io.vertx.reactivex.ext.web.openapi.RouterBuilder"
				));
				break;
			case RX_JAVA_3:
				additionalProperties.put(IS_RX_JAVA, Boolean.TRUE);
				additionalProperties.put(IS_RX_JAVA_3, Boolean.TRUE);
				verticleImports.addAll(Arrays.asList(
						"io.vertx.rxjava3.core.AbstractVerticle",
						"io.reactivex.rxjava3.core.Completable",
						"io.reactivex.rxjava3.core.Single",
						"io.vertx.rxjava3.core.AbstractVerticle",
						"io.vertx.rxjava3.core.http.HttpServer",
						"io.vertx.rxjava3.ext.web.Router",
						"io.vertx.rxjava3.ext.web.handler.CorsHandler",
						"io.vertx.rxjava3.ext.web.openapi.RouterBuilder"
				));
				break;
			default:
				additionalProperties.put(IS_VERTX_FUTURES, Boolean.TRUE);
				verticleImports.addAll(Arrays.asList(
						"io.vertx.core.AbstractVerticle",
						"io.vertx.core.Future",
						"io.vertx.core.Promise",
						"io.vertx.core.http.HttpServer",
						"io.vertx.ext.web.Router",
						"io.vertx.ext.web.handler.CorsHandler",
						"io.vertx.ext.web.openapi.RouterBuilder",
						"io.vertx.serviceproxy.ServiceBinder"
				));
				break;
		}
		additionalProperties.put("serverVerticleImports", verticleImports);
		
	}
}
