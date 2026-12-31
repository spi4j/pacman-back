package fr.pacman.back.core.property.project;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.eclipse.emf.ecore.EObject;

import fr.pacman.back.core.enumeration.PropertyStatus;
import fr.pacman.back.core.enumeration.PropertyTrigger;
import fr.pacman.back.core.property.PacmanProperty;
import fr.pacman.back.core.property.PropertiesCategory;
import fr.pacman.back.core.property.PropertiesHandler;
import fr.pacman.back.core.property.PropertyStrategy;

public final class ProjectProperties extends PropertiesCategory {

	private static final String c_noDefaultValue = "";

	/**
	 * Liste des clés de propriétés. Obligé de les mettre en public (par
	 * simplification et éviter de mettre un pattern plus complexe) pour ne pas
	 * avoir de duplication au niveau du projet de création pour une application
	 * cible.
	 */
	// version pacman/spi4j et version spring ?
	static final String c_project_suffixModel = "model";
	static final String c_project_suffixCommon = "domain";
	static final String c_project_suffixServer = "server";
	static final String c_project_suffixUpdate = "update";
	static final String c_project_suffixWebapp = "webapp";

	public static final String c_project_debug = "project.debug.enabled";
	public static final String c_project_version = "project.version";
	public static final String c_project_java_version = "project.java.version";
	public static final String c_project_name = "project.name";
	public static final String c_project_author = "project.author";
	public static final String c_project_package = "project.package";
	public static final String c_project_databases = "project.databases";
	public static final String c_project_security = "project.security.enabled";
	public static final String c_project_sso_auth = "project.sso.auth.enabled";
	public static final String c_project_idor_control = "project.params.control.enabled";
	public static final String c_project_crud = "project.crud.enabled";
	public static final String c_project_testsCrud = "project.tests.crud.enabled";
	public static final String c_project_fetchingStrategy = "project.fetchingstrategy.enabled";
	public static final String c_project_servicerequirements = "project.servicerequirements.enabled";
	public static final String c_project_library = "project.library.enabled";
	public static final String c_project_library_rs = "project.library.rs.enabled";
	public static final String c_project_profiler = "project.profiler.enabled";
	public static final String c_project_framework = "project.framework.type";
	public static final String c_project_type = "project.type";
	public static final String c_project_rs_log = "project.rs.log.enabled";
	public static final String c_project_rs_auth_log = "project.rs.auth.log.enabled";
	public static final String c_project_rs_push = "project.rs.push.enabled";
	public static final String c_project_rs_sign = "project.rs.sign.enabled";
	public static final String c_project_validation_jkw = "project.validation.jkw.enabled";
	public static final String c_project_apiReferencestrategy = "project.default.api.reference.strategy";

	// public static final String c_sql_idsuffix = "sql.id.suffix.enabled";
	public static final String c_sql_fields = "sql.table.fields";
	public static final String c_sql_tablePrefix = "sql.table.prefix";
	public static final String c_sql_tableSchema = "sql.table.schema";
	public static final String c_sql_tableXdmaj = "sql.table.field.xdmaj";
	public static final String c_sql_tableXdmajName = "sql.table.field.xdmaj.name";
	public static final String c_sql_tableXdmajType = "sql.table.field.xdmaj.type";
	public static final String c_sql_tableXdmajSize = "sql.table.field.xdmaj.size";
	public static final String c_sql_tableXdmajNull = "sql.table.field.xdmaj.null";
	public static final String c_sql_tableXdmajComment = "sql.table.field.xdmaj.comment";
	public static final String c_sql_tableXdmajDefault = "sql.table.field.xdmaj.default";
	public static final String c_sql_tableXtopsup = "sql.table.field.xtopsup";
	public static final String c_sql_tableXtopsupName = "sql.table.field.xtopsup.name";
	public static final String c_sql_tableXtopsupType = "sql.table.field.xtopsup.type";
	public static final String c_sql_tableXtopsupDefault = "sql.table.field.xtopsup.default";
	public static final String c_sql_tableXtopsupNull = "sql.table.field.xtopsup.null";
	public static final String c_sql_tableXtopsupComment = "sql.table.field.xtopsup.comment";
	public static final String c_sql_tableXtopsupSize = "sql.table.field.xtopsup.size";
	public static final String c_sql_tableXuuId = "sql.table.field.xuuid";
	public static final String c_sql_tableXuuIdName = "sql.table.field.xuuid.name";
	public static final String c_sql_tableXuuIdType = "sql.table.field.xuuid.type";
	public static final String c_sql_tableXuuIdDefault = "sql.table.field.xuuid.default";
	public static final String c_sql_tableXuuIdNull = "sql.table.field.xuuid.null";
	public static final String c_sql_tableXuuIdComment = "sql.table.field.xuuid.comment";
	public static final String c_sql_tableXuuIdSize = "sql.table.field.xuuid.size";
	public static final String c_sql_tableXField = "sql.table.field";

	public static final String c_requirement_prefix = "requirement.prefix";
	public static final String c_requirement_versionningInitial = "requirement.versionning.initial";
	public static final String c_requirement_categoryBaseLevel = "requirement.category.base.level";
	private static final String c_requirement_versionningInitialNone = "none";
	private static final String c_requirement_versionningInitialCurrent = "current";

	public static final String c_paging_mode = "paging.mode";
	public static final String c_paging_totalCount = "paging.total.count.key";
	public static final String c_paging_currentPageIdx = "paging.current.page.idx.key";
	public static final String c_paging_pageCount = "paging.page.count.key";
	public static final String c_paging_currentPageSize = "paging.current.page.size.key";

	// public static final String c_project_libraries =
	// "project.additional.libraries";
	// public static final String c_is_debug = "pacman.debug.enabled";
	public static final String c_is_wsHk2 = "project.ws.hk2.enabled";

	// public static final String c_is_wms = "project.wms.layer.enabled";

	// public static final String c_is_hashUserCode =
	// "pacman.usercode.hash.enabled";
	// public static final String c_is_displayReport =
	// "pacman.report.display.enabled";
	// public static final String c_is_lazyLoading =
	// "project.entity.lazyLoading.enabled";

	// public static final String c_is_httpEmbeddedServer =
	// "project.tomcat.enabled";
	// public static final String c_is_h2EmbeddedDatabase = "project.h2.enabled";

	public static final String c_is_log4j = "project.log4j.enabled";
	public static final String c_is_spi4jConfig = "config.files.enabled";

	// Tout
	// modifier
	// persistance

	public static final String c_tests_bdd_enabled = "tests.bdd.enabled";
	public static final String c_tests_domain_enabled = "tests.domain.enabled";
	public static final String c_rootfiles_generate_enabled = "application.rootfiles.generate";
	public static final String c_ws_security_scheme_id = "ws.security.scheme.spi4id";

	@Override
	protected String get_propertiesFileName() {
		return "project.properties";
	}

	@Override
	protected boolean is_defaultFileForAdditionalproperties() {
		return true;
	}

	@Override
	protected PacmanProperty[] initPacmanProperties() {
		return new PacmanProperty[] {
				PacmanProperty.newRequired(c_project_name, c_noDefaultValue,
						"Le nom de l'application (sert de prefixe pour l'ensemble des projets)"),

				PacmanProperty.newRequired(c_project_java_version, "21",
						"La version du language Java pour la compilation du projet"),

				PacmanProperty.newRequired(c_project_author, System.getProperty("user.name", "MINARM"),
						"L'auteur par defaut pour les fichiers generes"),

				PacmanProperty.newRequired(c_project_package, "com.mycompany.myproject",
						"Le package racine pour les sources du projet"),

				PacmanProperty.newRequired(c_project_profiler, "false",
						"Flag indiquant si le profiling est actif lors des generations"),

				PacmanProperty.newRequired(c_project_framework, "spring",
						"Type de framework pour le projet (Spring par defaut)",
						List.of(new ReactStrategy(), new Spi4jStrategy(), new SpringStrategy())),

				PacmanProperty.newRequired(c_project_type, "server", "Type de projet (server par defaut)"),

				PacmanProperty.newRequired(c_project_version, c_noDefaultValue, "La version de l'application"),

				PacmanProperty.newRequired(c_project_databases, "H2",
						"Les types de la base de donnees, parmi Oracle, H2, Mysql, MariaDB, Postgresql (plusieurs possibles, separes par des virgules)"),

				PacmanProperty.newRequired(c_requirement_prefix, "REQ_", "Le prefixe pour les annotations requirement"),

				PacmanProperty.newRequired(c_sql_tablePrefix, c_noDefaultValue,
						"Prefixe pour les tables de l'application ( format : xxx_ )"),

				PacmanProperty.newRequired(c_sql_tableSchema, c_noDefaultValue,
						"Nom du schema pour les tables de l'application ( format : xxx. )"),

				PacmanProperty.newRequired(c_sql_fields, c_noDefaultValue,
						"Champs additionnels pour les tables de l'application"),

				PacmanProperty.newRequired(c_project_validation_jkw, "true",
						"Interdiction des mots-clés java dans la modélisation"),

				PacmanProperty.newConditional(c_tests_domain_enabled, "true",
						"Activation des tests fonctionnels karate pour la couche métier (actif par defaut)"),

//				PacmanProperty.newRequired(c_is_debug, "false",
//						"Flag indiquant si le mode debug pour PacMan est actif (plus d'informations en cas d'erreur de generation)"),

//				PacmanProperty.newRequired(c_is_displayReport, "true",
//						"Flag indiquant si la generation doit afficher un rapport"),

//				PacmanProperty.newRequired(c_is_hashUserCode, "false",
//						"Flag indiquant si identifiants de balise user code sont en hash"),

//				PacmanProperty.newRequired(c_is_lazyLoading, "false",
//						"Flag indiquant si la generation de la couche de persistance (= Entity) se fait avec les methodes de LazyLoading"),

				PacmanProperty.newConditional(c_project_fetchingStrategy, "false",
						"Flag indiquant si la fetching strategy doit etre generee dans l'application (non actif par defaut)"),

				PacmanProperty.newRequired(c_project_servicerequirements, "true",
						"Flag indiquant si les service requirements doivent etre generes dans l'application (generes par defaut)"),

				PacmanProperty.newConditional(c_is_log4j, "true",
						"Flag indiquant si le log4j2.xml doit etre genere dans l'application (actif par defaut)"),

				PacmanProperty.newConditional(c_project_security, "false",
						"Flag pour la generation de la couche de securite (serveur / client) (non actif par defaut)"),

				PacmanProperty.newConditional(c_project_crud, "false",
						"Flag indiquant si une application des gestion des entites (crud) doit etre generee (non actif par defaut)"),

				PacmanProperty.newConditional(c_tests_bdd_enabled, "false",
						"Flag indiquant si les tests de comportement (JBehave) doivent etre generes (non actif par defaut)"),

				PacmanProperty.newConditional(c_project_library, "false",
						"Flag indiquant si le projet va servir comme librairie"),

				PacmanProperty.newConditional(c_project_sso_auth, "false",
						"Flag indiquant si le projet utilise la librairie sso pour authentification"),

				PacmanProperty.newConditional(c_project_rs_push, "false",
						"Flag indiquant si le projet utilise des services de type push (non par défaut)"),

				PacmanProperty.newConditional(c_project_rs_sign, "false",
						"Flag indiquant si le projet utilise des services de type signature et horodatage (non par défaut)"),

				PacmanProperty.newConditional(c_project_idor_control, "none",
						"Flag indiquant si le projet ajoute un contrôle sur la cohérence des paramètres rest"),

				PacmanProperty.newConditional(c_project_library_rs, "false",
						"Flag indiquant si le projet va servir comme librairie avec un import swagger",
						new WSLibraryStrategy()),

				PacmanProperty.newRequired(c_project_rs_log, "false",
						"Flag indiquant si on doit logger l'ensemble des appels rest"),

//				PacmanProperty.newRequired(c_project_apiReferencestrategy, "EMBEDDED",
//						"Stratégie d'exposition des références pour les appels rest (EMBEDDED par défaut)"),

				PacmanProperty.newRequired(c_project_rs_auth_log, "false",
						"Flag indiquant si on doit logger l'ensemble des authentifications par appels rest"),

				PacmanProperty.newRequired(c_rootfiles_generate_enabled, "false",
						"Flag indiquant si on permet la regeneration des fichiers pom.xml, web.xml et log4j2.xml (non par defaut)"
								+ "\n# ATTENTION : IL S'AGIT D'UNE RESTAURATION D'USINE ! PERTE DES VERSIONS ET DES AJOUTS."),

//				PacmanProperty.newRequired(c_is_wms, "false",
//						"Flag indiquant si on veut generer des micro services web (non actif par defaut)"),

				PacmanProperty.newConditional(c_is_wsHk2, "true",
						"Flag indiquant si on veut utiliser l'injection pour les services web REST (oui par defaut)"),

				PacmanProperty.newRequired(c_project_debug, "false",
						"Flag indiquant si la generation pour le projet fonctionne en mode debug (non par defaut)"),

				PacmanProperty.newConditional(c_project_testsCrud, "true",
						"Flag indiquant si les tests unitaires sur le crud doivent etre generes (generes par defaut)"),

				PacmanProperty.newRequired(c_requirement_categoryBaseLevel, "0",
						"Niveau de base pour le decoupage des exigences dans le code genere (0 : aucun decoupage)"),

				PacmanProperty.newRequired(c_requirement_versionningInitial, c_requirement_versionningInitialNone,
						"Version initiale mise lors de la premiere generation pour les tests de versionning d'exigence (\""
								+ "\n#" + c_requirement_versionningInitialNone + "\" : exigence non implementee ou \""
								+ c_requirement_versionningInitialCurrent + "\" pour la version du modele)"),

				PacmanProperty.newConditional(c_is_spi4jConfig, "false",
						"Utilisation du framework spi4j pour la gestion de fichiers de configuration"),

				PacmanProperty.newConditional(c_ws_security_scheme_id, "",
						"Schema de securite a generer si librairie REST et plusieurs schemas (vide par defaut)"),

//				PacmanProperty.newConditional(c_is_httpEmbeddedServer, "",
//						"Mise en place d'un serveur http embarque (jetty, tomcat)"),
//
//				PacmanProperty.newConditional(c_is_h2EmbeddedDatabase, "",
//						"Mise en place d'une base h2 embarque (non actif par defaut)"),

//				PacmanProperty.newRequired(c_project_libraries, "",
//						"Champs additionnels pour les librairies supplémentaires de l'application"),

				PacmanProperty.newConditional(c_paging_mode, c_noDefaultValue,
						"Mode de fonctionnement pour la pagination (auto, user, vide par defaut)",
						new PagingModeStrategy()),

				PacmanProperty.newConditional(c_paging_totalCount, "Resource-Count",
						"Propriete dans l'en-tête pour le stockage du nombre total d'occurences"),

				PacmanProperty.newConditional(c_paging_currentPageIdx, "Current-Page",
						"Propriete dans l'en-tête pour le stockage de l'index de page courante"),

				PacmanProperty.newConditional(c_paging_pageCount, "Page-Count",
						"Propriete dans l'en-tête pour le stockage du nombre de pages"),

				PacmanProperty.newConditional(c_paging_currentPageSize, "Current-Page-Size",
						"Propriete dans l'en-tête pour le stockage du nombre d'occurences pour la page courante"),

				PacmanProperty.newRequired(c_sql_fields, "", "Champs additionnels pour les tables SQL de l'application",
						new AdditionalFieldsStrategy()),

				PacmanProperty.newConditional(c_sql_tableXdmajName, "XDMAJ", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXdmajType, "Date", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXdmajSize, c_noDefaultValue,
						"Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXdmajNull, "true", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXdmajDefault, "current_date",
						"Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXdmajComment, "Date de mise a jour de la ligne.",
						"Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXtopsupName, "XTOPSUP",
						"Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXtopsupType, "XtopSup",
						"Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXtopsupDefault, "0", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXtopsupNull, "true", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXtopsupComment, "Indicateur de suppression logique",
						"Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXtopsupSize, "1", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXuuIdName, "UUID", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXuuIdType, "UUID", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXuuIdDefault, "", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXuuIdNull, "false", "Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXuuIdComment, "Iddentifiant unique universel",
						"Champ additionnel pour les tables SQL"),

				PacmanProperty.newConditional(c_sql_tableXuuIdSize, "", "Champ additionnel pour les tables SQL"),

		};
	}

	/**
	 * Definition des strategies pour les proprietes.
	 */

	/**
	 * Stratégie pour la
	 */
	private class WSLibraryStrategy extends PropertyStrategy {
		@Override
		protected PropertyTrigger getStrategyTrigger() {
			return PropertyTrigger.ALWAYS;
		}

		@Override
		protected void updateProperty(PacmanProperty p_pacmanProperty) {
			p_pacmanProperty.setStatus(PropertyStatus.REQUIRED);
		}

		@Override
		protected void doStrategy(Map<String, PacmanProperty> p_pacmanProperties) {
			if (Boolean.valueOf(getRefValue()))
				updateProperty(p_pacmanProperties.get(c_ws_security_scheme_id));
		}
	}

	/**
	 * Stratégie pour le framework spring. A titre indicatif il aurait aussi été
	 * possible de regrouper plusieurs stratégies (spring et spi4j par exemple) et
	 * de la nommer "FrameworkStrategy", dans ce cas au niveau de la méthode
	 * {@code "doStrategy"} on aurait positionné plusieurs if...au choix du
	 * développeur de générateurs.
	 */
	private class SpringStrategy extends PropertyStrategy {
		@Override
		protected PropertyTrigger getStrategyTrigger() {
			return PropertyTrigger.ALWAYS;
		}

		@Override
		protected void updateProperty(PacmanProperty p_pacmanProperty) {
			p_pacmanProperty.setStatus(PropertyStatus.REQUIRED);
		}

		@Override
		protected void doStrategy(Map<String, PacmanProperty> p_pacmanProperties) {
			if (getRefValue().indexOf("spring") != -1) {
				updateProperty(p_pacmanProperties.get(c_project_sso_auth));
				updateProperty(p_pacmanProperties.get(c_project_idor_control));
				updateProperty(p_pacmanProperties.get(c_tests_domain_enabled));
				updateProperty(p_pacmanProperties.get(c_project_rs_push));
				updateProperty(p_pacmanProperties.get(c_project_rs_sign));
			}
		}
	}

	/**
	 * Stratégie pour le framework spi4j.
	 */
	private class Spi4jStrategy extends PropertyStrategy {

		@Override
		protected PropertyTrigger getStrategyTrigger() {
			return PropertyTrigger.ALWAYS;
		}

		@Override
		protected void updateProperty(PacmanProperty p_pacmanProperty) {
			p_pacmanProperty.setStatus(PropertyStatus.REQUIRED);
		}

		@Override
		protected void doStrategy(Map<String, PacmanProperty> p_pacmanProperties) {
			if ("spi4j".equalsIgnoreCase(getRefValue())) {
				updateProperty(p_pacmanProperties.get(c_is_wsHk2));
				updateProperty(p_pacmanProperties.get(c_is_spi4jConfig));
				updateProperty(p_pacmanProperties.get(c_tests_bdd_enabled));
				updateProperty(p_pacmanProperties.get(c_project_fetchingStrategy));
				updateProperty(p_pacmanProperties.get(c_project_security));
				updateProperty(p_pacmanProperties.get(c_paging_mode));
				updateProperty(p_pacmanProperties.get(c_project_crud));
				updateProperty(p_pacmanProperties.get(c_project_library));
				updateProperty(p_pacmanProperties.get(c_project_library_rs));
				updateProperty(p_pacmanProperties.get(c_project_testsCrud));
				updateProperty(p_pacmanProperties.get(c_is_log4j));
			}
		}
	}

	/**
	 * Stratégie pour la pagination.
	 */
	private class PagingModeStrategy extends PropertyStrategy {

		@Override
		protected PropertyTrigger getStrategyTrigger() {
			return PropertyTrigger.ALWAYS;
		}

		@Override
		protected void updateProperty(PacmanProperty p_pacmanProperty) {
			p_pacmanProperty.setStatus(PropertyStatus.REQUIRED);
		}

		@Override
		protected void doStrategy(Map<String, PacmanProperty> p_pacmanProperties) {
			if (!getRefValue().isEmpty()) {
				updateProperty(p_pacmanProperties.get(c_paging_currentPageIdx));
				updateProperty(p_pacmanProperties.get(c_paging_currentPageSize));
				updateProperty(p_pacmanProperties.get(c_paging_pageCount));
				updateProperty(p_pacmanProperties.get(c_paging_totalCount));
			}
		}
	}

	/**
	 * Strategie pour la norme de nommage des methodes , classes, proprietes, etc...
	 */
	private class ReactStrategy extends PropertyStrategy {

		@Override
		protected PropertyTrigger getStrategyTrigger() {
			return PropertyTrigger.ONCREATE_CHANGE;
		}

		@Override
		protected void updateProperty(PacmanProperty p_pacmanProperty) {
			if ("react".equalsIgnoreCase(getRefValue())) {
				p_pacmanProperty.setValueFromIndexedDefaultValue(1);
				return;
			}
			p_pacmanProperty.setValueFromIndexedDefaultValue(0);
		}

		@Override
		protected void doStrategy(Map<String, PacmanProperty> p_pacmanProperties) {
			for (Entry<String, PacmanProperty> v_entry : p_pacmanProperties.entrySet()) {
				if (v_entry.getValue().getPropertyFileName().equals("nommage.properties"))
					updateProperty(v_entry.getValue());
			}
		}
	}

	/**
	 * Fonctionnement particulier pour les proprietes additionnelles. On se contente
	 * de lancer une exception si non trouvee.
	 * 
	 * @author MINARM.
	 */
	private class AdditionalFieldsStrategy extends PropertyStrategy {

		@Override
		protected PropertyTrigger getStrategyTrigger() {
			return PropertyTrigger.ALWAYS;
		}

		@Override
		protected void updateProperty(PacmanProperty p_pacmanProperty) {
			p_pacmanProperty.setStatus(PropertyStatus.REQUIRED);
		}

		@Override
		protected void doStrategy(Map<String, PacmanProperty> p_pacmanProperties) {
			if (null != getRefValue() && !getRefValue().isEmpty()) {
				for (String key : getRefValue().split(",")) {
					if (c_sql_tableXdmaj.equals(key)) {
						updateProperty(p_pacmanProperties.get(c_sql_tableXdmajName));
						updateProperty(p_pacmanProperties.get(c_sql_tableXdmajComment));
						updateProperty(p_pacmanProperties.get(c_sql_tableXdmajNull));
						updateProperty(p_pacmanProperties.get(c_sql_tableXdmajSize));
						updateProperty(p_pacmanProperties.get(c_sql_tableXdmajType));
						updateProperty(p_pacmanProperties.get(c_sql_tableXdmajDefault));
					}

					if (c_sql_tableXtopsup.equals(key)) {
						updateProperty(p_pacmanProperties.get(c_sql_tableXtopsupName));
						updateProperty(p_pacmanProperties.get(c_sql_tableXtopsupComment));
						updateProperty(p_pacmanProperties.get(c_sql_tableXtopsupNull));
						updateProperty(p_pacmanProperties.get(c_sql_tableXtopsupSize));
						updateProperty(p_pacmanProperties.get(c_sql_tableXtopsupType));
						updateProperty(p_pacmanProperties.get(c_sql_tableXtopsupDefault));
					}

					if (c_sql_tableXuuId.equals(key)) {
						updateProperty(p_pacmanProperties.get(c_sql_tableXuuIdName));
						updateProperty(p_pacmanProperties.get(c_sql_tableXuuIdComment));
						updateProperty(p_pacmanProperties.get(c_sql_tableXuuIdNull));
						updateProperty(p_pacmanProperties.get(c_sql_tableXuuIdSize));
						updateProperty(p_pacmanProperties.get(c_sql_tableXuuIdType));
						updateProperty(p_pacmanProperties.get(c_sql_tableXuuIdDefault));
					}
				}
			}
		}
	}

	public static String get_projectName(final Object p_object) {
		return PropertiesHandler.getProperty(c_project_name);
	}

	public static String get_projectPackage(final Object p_object) {
		return PropertiesHandler.getProperty(c_project_package);
	}

	public static String get_dataBasesNames(final Object p_object) {
		return PropertiesHandler.getProperty(c_project_databases);
	}

	public static boolean get_useServiceRequirements(final Object p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_servicerequirements));
	}

	public static boolean get_useTestsCRUD() {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_testsCrud));
	}

	public static boolean is_appCRUD() {
		// return PacmanPropertiesHandler.getProperty(c_appli);
		return false;
	}

	public static boolean get_useSpi4jSecurity(final Object p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_security));
	}

	public static String get_useTestBDD() {
		return PropertiesHandler.getProperty(c_tests_bdd_enabled);
	}

	public static boolean get_useTestDomain(final Object p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_tests_domain_enabled));
	}

	public static boolean is_library() {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_library));
	}

	public static boolean isLibraryRs() {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_library_rs));
	}

	public static boolean get_useRsLog(final Object p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_rs_log));
	}

	public static boolean get_useRsAuthLog(final Object p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_rs_auth_log));
	}

	public static boolean is_generateRootFiles() {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_rootfiles_generate_enabled));
	}

	public static boolean isModeDebug() {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_debug));
	}

//	public static String get_useWMS() {
//		return PropertiesHandler.getProperty(c_is_wms);
//	}

	public static Boolean get_useWsServiceInjection(final EObject p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_is_wsHk2));
	}

	public static String getWsSecuritySchemeId() {
		return PropertiesHandler.getProperty(c_ws_security_scheme_id);
	}

	public static String getVersion() {
		return PropertiesHandler.getProperty(c_project_version);
	}

	public static String get_requirementCategoryBaseLevel(final Object p_object) {
		return PropertiesHandler.getProperty(c_requirement_categoryBaseLevel);
	}

	public static String get_SQLAutoFields(final Object p_object) {
		return PropertiesHandler.getProperty(c_sql_fields);
	}

//	public static String getLibrariesAdditionalJars(Object p_object) {
//		return PropertiesHandler.getProperty(c_project_libraries);
//	}

	public static final String get_property(final String p_key) {
		return PropertiesHandler.getProperty(p_key);
	}

	public static final boolean is_applicationCrud(final Object p_object) {
		return true;
		// return PropertiesHandler.getProperty(c_is_crud);
	}

	public static final Boolean get_useRsPush(Object p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_rs_push));
	}

	public static final Boolean get_useRsSign(Object p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_rs_sign));
	}

	public static final Boolean get_useConfigFilesSpi4jFrwk(Object p_object) {
		return false;
		// return PropertiesHandler.getProperty(c_is_spi4jConfig);
	}

	public static String get_useLog4J(Object p_object) {
		return "false";
		// return PropertiesHandler.getProperty(c_is_log4j);
	}

	public static String get_authorName(Object p_object) {
		return PropertiesHandler.getProperty(c_project_author);
	}

	public static String get_requirementPrefix(Object p_object) {
		return PropertiesHandler.getProperty(c_requirement_prefix);
	}

	public static boolean use_idSQLSuffixForReferences(final Object p_object) {
		return true;
		// return PropertiesHandler.getProperty(c_is_sqlIdsuffix);
	}

	public static String get_SQLTablePrefix(final Object p_object) {
		return PropertiesHandler.getProperty(c_sql_tablePrefix);
	}

	public static String get_SQLTableSchema(final Object p_object) {
		return PropertiesHandler.getProperty(c_sql_tableSchema);
	}

	public static String useFetchingStrategy() {
		return PropertiesHandler.getProperty(c_project_fetchingStrategy);
	}

	public static String get_javaVersion(final Object p_object) {
		return PropertiesHandler.getProperty(c_project_java_version);
	}

	public static String get_pagingMode(final Object p_object) {
		return PropertiesHandler.getProperty(c_paging_mode);
	}

	public static String get_pagingTotalCountKey(final Object p_object) {
		return PropertiesHandler.getProperty(c_paging_totalCount);
	}

	public static String get_pagingCurrentPageSizeKey(final Object p_object) {
		return PropertiesHandler.getProperty(c_paging_currentPageSize);
	}

	public static String get_pagingCurrentPageIdxKey(final Object p_object) {
		return PropertiesHandler.getProperty(c_paging_currentPageIdx);
	}

	public static String get_javaPagingCount(final Object p_object) {
		return PropertiesHandler.getProperty(c_paging_pageCount);
	}

//	public static String get_apiReferenceStrategy(final Object p_object) {
//		return PropertiesHandler.getProperty(c_project_apiReferencestrategy);
//	}

//	public static String isDebugMode() {
//		return PropertiesHandler.getProperty(c_is_debug);
//	}

//	public static String get_httpEmbeddedServer() {
//		return PropertiesHandler.getProperty(c_is_httpEmbeddedServer);
//	}

//	public static String is_hashUserCode() {
//		return PropertiesHandler.getProperty(c_is_hashUserCode);
//	}

//	public static String get_H2EmbeddedDatabase() {
//		return PropertiesHandler.getProperty(c_is_h2EmbeddedDatabase);
//	}

	public static String get_XtoSupName(final Object p_object) {
		return PropertiesHandler.getProperty(c_sql_tableXtopsupName);
	}

	public static String get_XdMajName(final Object p_object) {
		return PropertiesHandler.getProperty(c_sql_tableXdmajName);
	}

	public static String get_XuuIdName(final Object p_object) {
		return PropertiesHandler.getProperty(c_sql_tableXuuIdName);
	}

//	public static String is_displayGeneratorReport() {
//		return PropertiesHandler.getProperty(c_is_displayReport);
//	}

	public static String get_type(final Object p_object) {
		return PropertiesHandler.getProperty(c_project_type);
	}

	public static String get_framework(final Object p_object) {
		return PropertiesHandler.getProperty(c_project_framework);
	}

	public static boolean isSpring() {
		return get_framework(null).indexOf("spring") != -1;
	}

	public static boolean isSpi4j() {
		return get_framework(null).indexOf("spi4j") != -1;
	}

	public static boolean isReact() {
		return get_framework(null).indexOf("react") != -1;
	}

	public static boolean is_javaType(final Object p_object) {
		return isSpring();
	}

	public static boolean isServerType() {
		return "server".equals(get_type(null));
	}

	public static boolean isClientType() {
		return "client".equals(get_type(null));
	}

	public static boolean isProfilerEnabled() {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_profiler));
	}

	public static boolean is_rsSSOAuthEnabled(final Object p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_sso_auth));
	}

	public static String get_rsIDORControl(final Object p_object) {
		return PropertiesHandler.getProperty(c_project_idor_control);
	}

	public static boolean is_validJKWEnabled(final Object p_object) {
		return Boolean.valueOf(PropertiesHandler.getProperty(c_project_validation_jkw));
	}

	public static String get_XtoSupKey(final Object p_object) {
		return c_sql_tableXtopsup;
	}

	public static String get_XdMajKey(final Object p_object) {
		return c_sql_tableXdmaj;
	}

	public static String get_XuuIdKey(final Object p_object) {
		return c_sql_tableXuuId;
	}

	public static String get_projectServerName(final Object p_object) {
		return get_projectName(p_object) + "-" + c_project_suffixServer;
	}

	public static String get_projectCommonName(final Object p_object) {
		return get_projectName(p_object) + "-" + c_project_suffixCommon;
	}

	public static String get_projectWebappName(final Object p_object) {
		return get_projectName(p_object) + "-" + c_project_suffixWebapp;
	}

	public static String get_projectModelName(final Object p_object) {
		return get_projectName(p_object) + "-" + c_project_suffixModel;
	}

	public static String get_suffixModel(final Object p_object) {
		return c_project_suffixModel;
	}

	public static String get_suffixCommon(final Object p_object) {
		return c_project_suffixCommon;
	}

	public static String get_suffixServer(final Object p_object) {
		return c_project_suffixServer;
	}

	public static String get_suffixWebapp(final Object p_object) {
		return c_project_suffixWebapp;
	}

	public static String get_suffixUpdate(final Object p_object) {
		return c_project_suffixUpdate;
	}
}
