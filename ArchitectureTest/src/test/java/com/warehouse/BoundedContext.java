package com.warehouse;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicContainer.dynamicContainer;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.util.Objects;

import org.junit.jupiter.api.DynamicNode;
import org.springframework.data.repository.Repository;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.Architectures;

class BoundedContext {
    private static final String API_PACKAGE = ".api";
    private static final String DOMAIN_PACKAGE = ".domain";
    private static final String INFRASTRUCTURE_PACKAGE = ".infrastructure";
    private static final String DOMAIN_MODEL_PACKAGE = DOMAIN_PACKAGE + ".model..";
    private static final String DOMAIN_ENUM_PACKAGE = DOMAIN_PACKAGE + ".enumeration";
    private static final String DOMAIN_VO_PACKAGE = DOMAIN_PACKAGE + ".vo";
    private static final String DOMAIN_VOS_PACKAGE = DOMAIN_VO_PACKAGE + "..";
    private static final String DOMAIN_SERVICE_PACKAGE = DOMAIN_PACKAGE + ".service..";
    private static final String DOMAIN_EXCEPTION_PACKAGE = DOMAIN_PACKAGE + ".exception..";
    private static final String DOMAIN_POLICY_PACKAGE = DOMAIN_PACKAGE + ".policy..";
    private static final String DOMAIN_EVENT_PACKAGE = DOMAIN_PACKAGE + ".event..";
    private static final String DOMAIN_HELPER_PACKAGE = DOMAIN_PACKAGE + ".helper..";
    private static final String DOMAIN_VALIDATOR_PACKAGE = DOMAIN_PACKAGE + ".validator..";
    private static final String DOMAIN_LISTENER_PACKAGE = DOMAIN_PACKAGE + ".listener..";
    private static final String DOMAIN_REGISTRY_PACKAGE = DOMAIN_PACKAGE + ".registry..";
    private static final String DOMAIN_CONTEXT_PACKAGE = DOMAIN_PACKAGE + ".context..";
    private static final String DOMAIN_PROVIDER_PACKAGE = DOMAIN_PACKAGE + ".provider..";
    private static final String APPLICATION_SERVICE_PACKAGE = DOMAIN_PACKAGE + ".port.primary..";
    private static final String APPLICATION_SERVICE_INTERFACES_PACKAGE = API_PACKAGE + ".port.primary..";
    private static final String DOMAIN_PERSISTENCE_PORT_PACKAGE = DOMAIN_PACKAGE + ".port.secondary";
    private static final String DOMAIN_PERSISTENCE_PORTS_PACKAGE = DOMAIN_PERSISTENCE_PORT_PACKAGE + "..";
    private static final String APPLICATION_PACKAGE = ".application";
    private static final String APPLICATION_LAYER_PACKAGE = APPLICATION_PACKAGE + "..";
    private static final String APPLICATION_SECONDARY_PORT_PACKAGE = APPLICATION_PACKAGE + ".port.secondary";
    private static final String INFRASTRUCTURE_PERSISTENCE_ADAPTER_PACKAGE =
            INFRASTRUCTURE_PACKAGE + ".adapter.secondary";
    private static final String INFRASTRUCTURE_PRIMARY_ADAPTER_PACKAGE =
            INFRASTRUCTURE_PACKAGE + ".adapter.primary";
    private static final String INFRASTRUCTURE_PERSISTENCE_ADAPTERS_PACKAGE =
            INFRASTRUCTURE_PERSISTENCE_ADAPTER_PACKAGE + "..";
    private static final String INFRASTRUCTURE_PRIMARY_ADAPTERS_PACKAGE =
            INFRASTRUCTURE_PRIMARY_ADAPTER_PACKAGE + "..";
    private static final String SUFFIX_REPOSITORY = "Repository";
    private static final String PREFIX_ABSTRACT = "Abstract";
    private static final String COMMON_ENUM_VALUE = "com.warehouse.commonassets.enumeration.EnumValue";



    private String name;
    private String rootPackage;

    private JavaClasses domainClasses;
    private JavaClasses allClasses;
    private JavaClasses layeredClasses;
    private JavaClasses domainModelClasses;
    private JavaClasses portClasses;
    private JavaClasses adapterClasses;

    private ArchRule hexagonalArchitectureRule;
    private ArchRule domainRepositoryInterfacesRule;
    private ArchRule adapterRepositoryInterfacesRule;
    private ArchRule enumsInProperPackageRule;

    BoundedContext(final String name, final String rootPackage) {
        this.rootPackage = rootPackage;
        this.name = name;
        setUpRules();
        setUpClasses();
    }

    private void setUpRules() {
        hexagonalArchitectureRule =
                Architectures.onionArchitecture()
                        .domainModels(
                                pack(DOMAIN_MODEL_PACKAGE),
                                pack(DOMAIN_VOS_PACKAGE),
                                pack(DOMAIN_ENUM_PACKAGE + ".."),
                                pack(DOMAIN_POLICY_PACKAGE),
                                pack(DOMAIN_EXCEPTION_PACKAGE),
                                pack(DOMAIN_EVENT_PACKAGE),
                                pack(DOMAIN_HELPER_PACKAGE),
                                pack(DOMAIN_VALIDATOR_PACKAGE)
                        ).domainServices(
                                pack(DOMAIN_SERVICE_PACKAGE),
                                pack(DOMAIN_PERSISTENCE_PORTS_PACKAGE),
                                pack(DOMAIN_LISTENER_PACKAGE),
                                pack(DOMAIN_REGISTRY_PACKAGE),
                                pack(DOMAIN_CONTEXT_PACKAGE),
                                pack(DOMAIN_PROVIDER_PACKAGE))
                        .applicationServices(pack(APPLICATION_SERVICE_PACKAGE), pack(APPLICATION_LAYER_PACKAGE))
                        .adapter("primaryAdapters", pack(INFRASTRUCTURE_PRIMARY_ADAPTERS_PACKAGE))
                        .adapter("persistenceAdapters", pack(INFRASTRUCTURE_PERSISTENCE_ADAPTERS_PACKAGE))
                        .withOptionalLayers(true);


        domainRepositoryInterfacesRule =
                classes().that().haveSimpleNameEndingWith(SUFFIX_REPOSITORY)
                        .and().areNotAssignableTo(Repository.class)
                        .should().resideInAnyPackage(pack(DOMAIN_PERSISTENCE_PORT_PACKAGE),
                                pack(APPLICATION_SECONDARY_PORT_PACKAGE))
                        .andShould().beInterfaces().orShould().haveSimpleNameStartingWith(PREFIX_ABSTRACT)
                        .allowEmptyShould(true);

        adapterRepositoryInterfacesRule =
                classes().that().resideInAPackage(pack(INFRASTRUCTURE_PACKAGE) + "..")
                        .and().haveSimpleNameEndingWith(SUFFIX_REPOSITORY)
                        .should().beInterfaces().andShould().beAssignableTo(Repository.class)
                        .orShould().haveSimpleNameStartingWith(PREFIX_ABSTRACT)
                        .allowEmptyShould(true);

        enumsInProperPackageRule =
                classes().that().areEnums()
                        .and().resideInAPackage(pack(DOMAIN_PACKAGE + ".."))
                        .should().beAssignableTo(COMMON_ENUM_VALUE)
                        .orShould().beAssignableTo(pack(DOMAIN_ENUM_PACKAGE) + ".EnumValue")
                        .allowEmptyShould(true);
    }

    private void setUpClasses() {
        this.allClasses = GenericDynamicTestUtils.importClasses(pack(DOMAIN_PACKAGE), pack(INFRASTRUCTURE_PACKAGE));
        this.domainClasses = GenericDynamicTestUtils.importClasses(pack(DOMAIN_PACKAGE));
        this.layeredClasses = GenericDynamicTestUtils.importClasses(pack(DOMAIN_PACKAGE), pack(APPLICATION_PACKAGE),
                pack(INFRASTRUCTURE_PACKAGE));
        this.domainModelClasses = GenericDynamicTestUtils.importClasses(pack(DOMAIN_MODEL_PACKAGE));
        this.portClasses = GenericDynamicTestUtils.importClasses(pack(DOMAIN_PERSISTENCE_PORT_PACKAGE),
                pack(APPLICATION_SECONDARY_PORT_PACKAGE));
        this.adapterClasses = GenericDynamicTestUtils.importClasses(pack(INFRASTRUCTURE_PERSISTENCE_ADAPTER_PACKAGE));
    }

    @BoundedContextTest
    private DynamicNode domainObjectsShouldNotHaveGetters() {
        return dynamicContainer(name + " domain object classes should not have getters",
                domainModelClasses.stream().filter(JavaClass::isTopLevelClass).map(javaClass ->
                        GenericDynamicTestUtils.classShouldNotHaveMethodStartsWith(javaClass, "get")));
    }

    @BoundedContextTest
    private DynamicNode domainObjectsShouldNotHaveSetters() {
        return dynamicContainer(name + " domain object classes should not have setters",
                domainModelClasses.stream().filter(JavaClass::isTopLevelClass).map(javaClass ->
                GenericDynamicTestUtils.classShouldNotHaveMethodStartsWith(javaClass, "set")));
    }

    @BoundedContextTest
    private DynamicNode domainWithoutLog4J() {
        return dynamicContainer(name + " domain objects classes should not have dependencies to logging framework",
                domainClasses.stream().map(
                        javaClass -> GenericDynamicTestUtils.classShouldNotHaveDependenciesToPackage(javaClass, "org.slf4j")
                ));
    }

    @BoundedContextTest
    private DynamicNode domainWithoutSpring() {
        return dynamicContainer(name + " domain object classes should not have dependencies to spring framework",
				domainClasses.stream()
                        .map(javaClass -> GenericDynamicTestUtils
						.classShouldNotHaveDependenciesToPackage(javaClass, "org.springframework")));
    }

    @BoundedContextTest
    private DynamicNode domainWithoutConfiguration() {
        return dynamicContainer(name + " domain object classes should not have configuration annotations",
                domainClasses.stream()
                        .map(javaClass -> GenericDynamicTestUtils
                                .classShouldNotHaveDependenciesToPackage(javaClass, "configuration")));
    }

	@BoundedContextTest
	private DynamicNode portsShouldHaveAdapters() {
		return dynamicContainer(name + " defined ports should have adapter implementations",
				portClasses.stream().filter(JavaClass::isTopLevelClass).filter(JavaClass::isInterface)
						.map(javaClass -> dynamicTest(javaClass.getFullName() + " should have adapter implementation",
								() -> assertTrue(adapterClasses.stream()
										.anyMatch(adapterClass -> adapterClass.getAllRawInterfaces().stream()
												.anyMatch(adapterInterface -> adapterInterface.getFullName()
														.equals(javaClass.getFullName())))))));
	}

    @BoundedContextTest
    private DynamicNode layersShouldFollowOnionArchitecture() {
        return dynamicTest(name + " layers should follow onion architecture",
                () -> hexagonalArchitectureRule.check(layeredClasses));
    }

    @BoundedContextTest
    private DynamicNode domainRepositoriesShouldBePortInterfaces() {
        return dynamicTest(name + " domain repositories should be port interfaces",
                () -> domainRepositoryInterfacesRule.check(layeredClasses));
    }

    @BoundedContextTest
    private DynamicNode adapterRepositoriesShouldBeFrameworkRepositories() {
        return dynamicTest(name + " adapter repositories should be framework repositories",
                () -> adapterRepositoryInterfacesRule.check(layeredClasses));
    }

    @BoundedContextTest
    private DynamicNode enumsShouldResideInProperPackage() {
        return dynamicTest(name + " enum classes should reside in proper package",
                () -> enumsInProperPackageRule.check(allClasses));
    }

    DynamicNode boundedContextTests() {
        return dynamicContainer(name + " bounded context tests", BoundedContextTestScanner.scanForTests(this));
    }

    private String pack(final String packageName) {
        return rootPackage + packageName;
    }


    static BoundedContextBuilder builder() {
        return new BoundedContextBuilder();
    }

    public static class BoundedContextBuilder {

        private String name;
        private String rootPackage;

        BoundedContextBuilder() {
        }

        public BoundedContextBuilder name(final String name) {
            this.name = name;
            return this;
        }

        public BoundedContextBuilder rootPackage(final String rootPackage) {
            this.rootPackage = rootPackage;
            return this;
        }

        public BoundedContext build() {
            return new BoundedContext(name, rootPackage);
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            final BoundedContextBuilder that = (BoundedContextBuilder) o;
            return Objects.equals(name, that.name) && Objects.equals(rootPackage, that.rootPackage);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, rootPackage);
        }
    }

}
