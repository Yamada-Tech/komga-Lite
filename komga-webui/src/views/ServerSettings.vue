<template>
  <v-container fluid class="pa-6">
    <v-row>
      <v-col><span class="text-h5">{{ $t('server_settings.server_settings') }}</span></v-col>
    </v-row>
    <v-row>
      <v-col cols="auto">
        <v-select
          v-model="form.thumbnailSize"
          @change="$v.form.thumbnailSize.$touch()"
          :items="thumbnailSizes"
          :label="$t('server_settings.label_thumbnail_size')"
          hide-details
        />
        <v-checkbox
          v-model="form.deleteEmptyCollections"
          @change="$v.form.deleteEmptyCollections.$touch()"
          :label="$t('server_settings.label_delete_empty_collections')"
          hide-details
        />
        <v-checkbox
          v-model="form.deleteEmptyReadLists"
          @change="$v.form.deleteEmptyReadLists.$touch()"
          :label="$t('server_settings.label_delete_empty_readlists')"
          hide-details
        />
        <v-text-field
          v-model="form.taskPoolSize"
          @input="$v.form.taskPoolSize.$touch()"
          @blur="$v.form.taskPoolSize.$touch()"
          :error-messages="taskPoolSizeErrors"
          :label="$t('server_settings.label_task_pool_size')"
          type="number"
          min="1"
          class="mt-4"
        />
        <v-text-field
          v-model="form.rememberMeDurationDays"
          @input="$v.form.rememberMeDurationDays.$touch()"
          @blur="$v.form.rememberMeDurationDays.$touch()"
          :error-messages="rememberMeDurationErrors"
          :label="$t('server_settings.label_rememberme_duration')"
          :hint="$t('server_settings.requires_restart')"
          persistent-hint
          type="number"
          min="1"
          class="mt-4"
        />
        <v-checkbox
          v-model="form.renewRememberMeKey"
          @change="$v.form.renewRememberMeKey.$touch()"
          label="Regenerate the RememberMe key"
          persistent-hint
          :hint="$t('server_settings.requires_restart')"
        />

        <v-text-field
          v-model="form.serverPort"
          @input="$v.form.serverPort.$touch()"
          @blur="$v.form.serverPort.$touch()"
          :error-messages="serverPortErrors"
          :placeholder="existingSettings.serverPort?.configurationSource?.toString()"
          :persistent-placeholder="!!existingSettings.serverPort?.configurationSource"
          :hint="$t('server_settings.requires_restart')"
          persistent-hint
          clearable
          :label="$t('server_settings.label_server_port')"
          type="number"
          min="1"
          max="65535"
          class="mt-4"
        >
          <template v-slot:append v-if="!!existingSettings.serverPort?.configurationSource">
            <v-tooltip bottom>
              <template v-slot:activator="{ on }">
                <v-icon v-on="on">
                  mdi-information-outline
                </v-icon>
              </template>
              {{ $t('server_settings.config_precedence') }}
            </v-tooltip>
          </template>
        </v-text-field>

        <v-text-field
          v-model="form.serverContextPath"
          @input="$v.form.serverContextPath.$touch()"
          @blur="$v.form.serverContextPath.$touch()"
          :error-messages="serverContextPathErrors"
          :placeholder="existingSettings.serverContextPath?.configurationSource"
          :persistent-placeholder="!!existingSettings.serverContextPath?.configurationSource"
          :hint="$t('server_settings.requires_restart')"
          persistent-hint
          clearable
          :label="$t('server_settings.label_server_context_path')"
          class="mt-4"
        >
          <template v-slot:append v-if="!!existingSettings.serverContextPath?.configurationSource">
            <v-tooltip bottom>
              <template v-slot:activator="{ on }">
                <v-icon v-on="on">
                  mdi-information-outline
                </v-icon>
              </template>
              {{ $t('server_settings.config_precedence') }}
            </v-tooltip>
          </template>
        </v-text-field>

        <v-checkbox
          v-model="form.webdavEnabled"
          @change="$v.form.webdavEnabled.$touch()"
          :label="$t('server_settings.label_webdav_enabled')"
          :hint="$t('server_settings.hint_webdav_enabled')"
          persistent-hint
        />

        <v-checkbox
          v-model="form.koboProxy"
          @change="$v.form.koboProxy.$touch()"
          :label="$t('server_settings.label_kobo_proxy')"
          hide-details
        />

        <v-text-field
          v-model="form.koboPort"
          @input="$v.form.koboPort.$touch()"
          @blur="$v.form.koboPort.$touch()"
          :error-messages="koboPortErrors"
          clearable
          :label="$t('server_settings.label_kobo_port')"
          :hint="$t('server_settings.hint_kobo_port')"
          persistent-hint
          type="number"
          min="1"
          max="65535"
          class="mt-4"
        />

        <file-browser-dialog
          v-model="modalFileBrowserKepubify"
          @confirm="$v.form.kepubifyPath.$touch()"
          :path.sync="form.kepubifyPath"
          :show-files="true"
        />

        <v-text-field
          v-model="form.kepubifyPath"
          @input="$v.form.kepubifyPath.$touch()"
          @blur="$v.form.kepubifyPath.$touch()"
          :error-messages="serverContextPathErrors"
          :placeholder="existingSettings.kepubifyPath?.configurationSource"
          :persistent-placeholder="!!existingSettings.kepubifyPath?.configurationSource"
          clearable
          :label="$t('server_settings.label_kepubify_path')"
          class="mt-4"
        >
          <template v-slot:append v-if="!!existingSettings.kepubifyPath?.configurationSource">
            <v-tooltip bottom>
              <template v-slot:activator="{ on }">
                <v-icon v-on="on">
                  mdi-information-outline
                </v-icon>
              </template>
              {{ $t('server_settings.config_precedence') }}
            </v-tooltip>
          </template>

          <template v-slot:append-outer>
            <v-btn small @click="modalFileBrowserKepubify = true">{{ $t('dialog.edit_library.button_browse') }}</v-btn>
          </template>
        </v-text-field>

        <v-divider class="mt-6 mb-4"/>

        <span class="text-subtitle-1">{{ $t('server_settings.branding') }}</span>

        <v-text-field
          v-model="form.siteName"
          @input="$v.form.siteName.$touch()"
          @blur="$v.form.siteName.$touch()"
          :placeholder="defaultSiteName"
          :persistent-placeholder="true"
          clearable
          :label="$t('server_settings.label_site_name')"
          :hint="$t('server_settings.hint_site_name')"
          persistent-hint
          class="mt-4"
        />

        <div class="mt-4">
          <div class="text-body-2 mb-2">{{ $t('server_settings.label_logo') }}</div>
          <div class="d-flex align-center">
            <v-avatar tile size="72" color="grey lighten-4">
              <v-img :src="logoPreviewSrc" contain/>
            </v-avatar>
            <div class="ml-4">
              <v-btn small
                     color="primary"
                     outlined
                     @click="pickLogo"
              >{{ $t('server_settings.btn_upload_logo') }}
              </v-btn>
              <v-btn small
                     outlined
                     class="ml-2"
                     :disabled="!logoAvailable"
                     @click="removeLogo"
              >{{ $t('server_settings.btn_delete_logo') }}
              </v-btn>
              <input ref="logoInput"
                     hidden
                     type="file"
                     accept="image/png"
                     @change="logoFileSelected">
            </div>
          </div>
          <div class="text-caption mt-2">{{ $t('server_settings.hint_logo') }}</div>
        </div>

      </v-col>
    </v-row>
    <v-row>
      <v-col cols="auto">
        <v-btn @click="refreshSettings"
               :disabled="discardDisabled"
        >{{ $t('common.discard') }}
        </v-btn>
      </v-col>
      <v-col cols="auto">
        <v-btn color="primary"
               :disabled="saveDisabled"
               @click="saveSettings"
        >{{ $t('common.save_changes') }}
        </v-btn>
      </v-col>
    </v-row>

    <confirmation-dialog
      v-model="dialogRegenerateThumbnails"
      :title="$t('server_settings.dialog_regenerate_thumbnails.title')"
      :body="$t('server_settings.dialog_regenerate_thumbnails.body')"
      :button-confirm="$t('server_settings.dialog_regenerate_thumbnails.btn_confirm')"
      :button-alternate="$t('server_settings.dialog_regenerate_thumbnails.btn_alternate')"
      :button-cancel="$t('server_settings.dialog_regenerate_thumbnails.btn_cancel')"
      @confirm="regenerateThumbnails(true)"
      @alternate="regenerateThumbnails(false)"
    />

    <v-snackbar v-model="snackbar">
      {{ snackText }}
      <template v-slot:action="{ attrs }">
        <v-btn text
               v-bind="attrs"
               @click="snackbar = false"
        >{{ $t('common.close') }}
        </v-btn>
      </template>
    </v-snackbar>
  </v-container>
</template>

<script lang="ts">
import {SettingsDto, ThumbnailSizeDto} from '@/types/komga-settings'
import Vue from 'vue'
import {helpers, maxValue, minValue, required} from 'vuelidate/lib/validators'
import ConfirmationDialog from '@/components/dialogs/ConfirmationDialog.vue'
import FileBrowserDialog from '@/components/dialogs/FileBrowserDialog.vue'
import {DEFAULT_SITE_NAME, logoUrl} from '@/functions/branding'
import defaultLogo from '../assets/logo.svg'

const contextPath = helpers.regex('contextPath', /^\/[-a-zA-Z0-9_\/]*[a-zA-Z0-9]$/)

export default Vue.extend({
  name: 'ServerSettings',
  components: {FileBrowserDialog, ConfirmationDialog},
  data: () => ({
    form: {
      deleteEmptyCollections: false,
      deleteEmptyReadLists: false,
      rememberMeDurationDays: 365,
      renewRememberMeKey: false,
      thumbnailSize: ThumbnailSizeDto.DEFAULT,
      taskPoolSize: 1,
      serverPort: 25600,
      serverContextPath: '',
      koboProxy: false,
      koboPort: undefined,
      kepubifyPath: undefined,
      siteName: '',
      webdavEnabled: true,
    },
    existingSettings: {} as SettingsDto,
    dialogRegenerateThumbnails: false,
    modalFileBrowserKepubify: false,
    defaultSiteName: DEFAULT_SITE_NAME,
    snackbar: false,
    snackText: '',
    logoPendingUpload: false,
  }),
  validations: {
    form: {
      deleteEmptyCollections: {},
      deleteEmptyReadLists: {},
      rememberMeDurationDays: {
        minValue: minValue(1),
        required,
      },
      renewRememberMeKey: {},
      thumbnailSize: {},
      taskPoolSize: {
        minValue: minValue(1),
        required,
      },
      serverPort: {
        minValue: minValue(1),
        maxValue: maxValue(65535),
      },
      serverContextPath: {
        contextPath,
      },
      koboProxy: {},
      koboPort: {
        minValue: minValue(1),
        maxValue: maxValue(65535),
      },
      kepubifyPath: {},
      siteName: {},
      webdavEnabled: {},
    },
  },
  mounted() {
    this.refreshSettings()
  },
  computed: {
    logoAvailable(): boolean {
      return this.$store.getters.logoAvailable
    },
    logoPreviewSrc(): string {
      return this.logoAvailable ? logoUrl(this.$store.getters.logoVersion) : defaultLogo
    },
    thumbnailSizes(): any[] {
      return Object.keys(ThumbnailSizeDto).map(x => ({
        text: this.$t(`enums.thumbnail_size.${x}`),
        value: x,
      }))
    },
    rememberMeDurationErrors(): string[] {
      const errors = [] as string[]
      if (!this.$v.form?.rememberMeDurationDays?.$dirty) return errors
      !this.$v?.form?.rememberMeDurationDays?.minValue && errors.push(this.$t('validation.one_or_more').toString())
      !this.$v?.form?.rememberMeDurationDays?.required && errors.push(this.$t('common.required').toString())
      return errors
    },
    taskPoolSizeErrors(): string[] {
      const errors = [] as string[]
      if (!this.$v.form?.taskPoolSize?.$dirty) return errors
      !this.$v?.form?.taskPoolSize?.minValue && errors.push(this.$t('validation.one_or_more').toString())
      !this.$v?.form?.taskPoolSize?.required && errors.push(this.$t('common.required').toString())
      return errors
    },
    serverPortErrors(): string[] {
      const errors = [] as string[]
      if (!this.$v.form?.serverPort?.$dirty) return errors;
      (!this.$v?.form?.serverPort?.minValue || !this.$v?.form?.serverPort?.maxValue) && errors.push(this.$t('validation.tcp_port').toString())
      return errors
    },
    serverContextPathErrors(): string[] {
      const errors = [] as string[]
      if (!this.$v.form?.serverContextPath?.$dirty) return errors
      !this.$v?.form?.serverContextPath?.contextPath && errors.push(this.$t('validation.context_path').toString())
      return errors
    },
    koboPortErrors(): string[] {
      const errors = [] as string[]
      if (!this.$v.form?.koboPort?.$dirty) return errors;
      (!this.$v?.form?.koboPort?.minValue || !this.$v?.form?.koboPort?.maxValue) && errors.push(this.$t('validation.tcp_port').toString())
      return errors
    },
    saveDisabled(): boolean {
      return this.$v.form.$invalid || !this.$v.form.$anyDirty
    },
    discardDisabled(): boolean {
      return !this.$v.form.$anyDirty
    },
  },
  methods: {
    async refreshSettings() {
      const settings = await (this.$komgaSettings.getSettings())
      this.$_.merge(this.form, settings)
      this.form.serverPort = settings.serverPort.databaseSource
      this.form.serverContextPath = settings.serverContextPath.databaseSource
      this.form.kepubifyPath = settings.kepubifyPath.databaseSource
      this.form.siteName = settings.siteName ?? ''
      this.$_.merge(this.existingSettings, settings)
      await this.$store.dispatch('getBranding')
      this.logoPendingUpload = false
      this.$v.form.$reset()
    },
    pickLogo() {
      (this.$refs.logoInput as HTMLInputElement).click()
    },
    async logoFileSelected(event: Event) {
      const input = event.target as HTMLInputElement
      const file = input.files?.item(0)
      if (!file) return
      try {
        await this.$komgaSettings.uploadLogo(file)
        await this.$store.dispatch('getBranding')
        this.logoPendingUpload = true
        this.snackText = this.$t('server_settings.logo_uploaded').toString()
      } catch (e) {
        this.snackText = (e as Error).message
      } finally {
        input.value = ''
        this.snackbar = true
      }
    },
    async removeLogo() {
      try {
        await this.$komgaSettings.deleteLogo()
        await this.$store.dispatch('getBranding')
        this.snackText = this.$t('server_settings.logo_deleted').toString()
      } catch (e) {
        this.snackText = (e as Error).message
      }
      this.snackbar = true
    },
    async saveSettings() {
      const newSettings = {}
      let thumbnailSizeHasChanged = false
      if (this.$v.form?.deleteEmptyCollections?.$dirty)
        this.$_.merge(newSettings, {deleteEmptyCollections: this.form.deleteEmptyCollections})
      if (this.$v.form?.deleteEmptyReadLists?.$dirty)
        this.$_.merge(newSettings, {deleteEmptyReadLists: this.form.deleteEmptyReadLists})
      if (this.$v.form?.rememberMeDurationDays?.$dirty)
        this.$_.merge(newSettings, {rememberMeDurationDays: this.form.rememberMeDurationDays})
      if (this.$v.form?.renewRememberMeKey?.$dirty)
        this.$_.merge(newSettings, {renewRememberMeKey: this.form.renewRememberMeKey})
      if (this.$v.form?.thumbnailSize?.$dirty) {
        this.$_.merge(newSettings, {thumbnailSize: this.form.thumbnailSize})
        thumbnailSizeHasChanged = this.existingSettings.thumbnailSize != this.form.thumbnailSize
      }
      if (this.$v.form?.taskPoolSize?.$dirty)
        this.$_.merge(newSettings, {taskPoolSize: this.form.taskPoolSize})
      if (this.$v.form?.serverPort?.$dirty)
        this.$_.merge(newSettings, {serverPort: this.form.serverPort})
      if (this.$v.form?.serverContextPath?.$dirty)
        // coerce empty string to null
        this.$_.merge(newSettings, {serverContextPath: this.form.serverContextPath || null})

      if (this.$v.form?.koboProxy?.$dirty)
        this.$_.merge(newSettings, {koboProxy: this.form.koboProxy})
      if (this.$v.form?.koboPort?.$dirty)
        this.$_.merge(newSettings, {koboPort: this.form.koboPort})
      if (this.$v.form?.kepubifyPath?.$dirty)
        this.$_.merge(newSettings, {kepubifyPath: this.form.kepubifyPath})
      if (this.$v.form?.siteName?.$dirty)
        // empty string means: revert to the default site name
        this.$_.merge(newSettings, {siteName: this.form.siteName || null})
      if (this.$v.form?.webdavEnabled?.$dirty)
        this.$_.merge(newSettings, {webdavEnabled: this.form.webdavEnabled})

      await this.$komgaSettings.updateSettings(newSettings)
      await this.refreshSettings()

      if (thumbnailSizeHasChanged) {
        this.dialogRegenerateThumbnails = true
      }
    },
    regenerateThumbnails(forBiggerResultOnly: boolean) {
      this.$komgaBooks.regenerateThumbnails(forBiggerResultOnly)
    },
  },
})
</script>

<style scoped>

</style>
