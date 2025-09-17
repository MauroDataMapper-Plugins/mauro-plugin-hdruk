package org.maurodata.plugins.hdruk

import groovy.json.JsonSlurper
import jakarta.inject.Singleton
import org.maurodata.domain.datamodel.DataModel
import org.maurodata.domain.model.AdministeredItem
import org.maurodata.profile.Profile
import org.maurodata.profile.ProfileField
import org.maurodata.profile.ProfileFieldDataType
import org.maurodata.profile.ProfileSection

@Singleton
class GatewayProfile implements Profile {

    String version = "1.0.0"

    String displayName = "HDRUK Gateway Profile"

    String description = ""

    JsonSlurper jsonSlurper

    def profileJson

    List<ProfileSection> sections = []

    GatewayProfile() {
        jsonSlurper = new JsonSlurper()
        profileJson = jsonSlurper.parse(this.getClass().getClassLoader().getResourceAsStream('4.0.0.form.json'))
        loadSections()
    }

    @Override
    String getMetadataNamespace() {
        getClass().getPackage().getName()
    }

    @Override
    boolean isApplicableForDomain(AdministeredItem item) {
        item instanceof DataModel
    }

    void loadSections() {
        ProfileSection parentSection = new ProfileSection()
        sections.add(parentSection)
        parentSection.label = "HDR UK"

        profileJson.schema_fields.each {schemaField ->

            List<String> location = schemaField.location.toString().split('\\.')
            ProfileSection currentSection = parentSection
            location.removeLast()
            location.each {sectionName ->
                ProfileSection nextSection = currentSection.sections.find {it.label == sectionName}
                if (!nextSection) {
                    nextSection = new ProfileSection()
                    currentSection.sections.add(nextSection)
                    nextSection.label = sectionName
                }
                currentSection = nextSection
            }

            ProfileField profileField = new ProfileField()
            currentSection.fields.add(profileField)
            profileField.fieldName = schemaField.title
            profileField.description = schemaField.description
            profileField.metadataPropertyName = schemaField.location
            if (schemaField.types.class != String && schemaField.types.options) {
                profileField.dataType = ProfileFieldDataType.ENUMERATION
                profileField.allowedValues = []
                schemaField.types.options.each {typeOption ->
                    if (typeOption) {
                        profileField.allowedValues.add(typeOption.toString().trim())
                    }
                }
            } else if (schemaField.types == "date") {
                profileField.dataType = ProfileFieldDataType.DATE
            } else if (schemaField.types == "datetime") {
                profileField.dataType = ProfileFieldDataType.DATETIME
            } else if (schemaField.types == "int") {
                profileField.dataType = ProfileFieldDataType.INT
            } else if (schemaField.types == "str") {
                profileField.dataType = ProfileFieldDataType.STRING
            } else if (schemaField.types.class != String &&
                       (schemaField.types.pattern ||
                        schemaField.types.format ||
                        schemaField.types.maxLength <= 150)) {
                profileField.dataType = ProfileFieldDataType.STRING
                if(schemaField.types.pattern) {
                    profileField.regularExpression = schemaField.types.pattern
                }
            } else {
                System.err.println("${profileField.fieldName} - ${schemaField.types}")
                profileField.dataType = ProfileFieldDataType.TEXT
            }
        }
    }


}
