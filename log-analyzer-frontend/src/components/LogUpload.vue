<template>
  <div class="log-upload">
    <h2 class="upload-title">Upload Log File for Analysis</h2>
    <form @submit.prevent="uploadLog" class="upload-form">
      <div class="form-group">
        <label>Log Format:</label>
        <select v-model="selectedFormat" class="format-select">
          <option value="text">Plain Text</option>
          <option value="json">JSON</option>
          <option value="xml">XML</option>
        </select>
      </div>
      <input
          type="file"
          ref="fileInput"
          class="file-input"
          accept=".txt,.log,.json,.xml"
      />
      <button type="submit" class="upload-btn">Upload</button>
    </form>

    <div class="dashboard-section">
      <h3>Dashboard Statistics</h3>
      <div class="stats-grid">
        <div class="stat-card">
          <h4>Total Analyses</h4>
          <p>{{ stats.totalAnalyses }}</p>
        </div>
        <div class="stat-card">
          <h4>Total Errors</h4>
          <p>{{ stats.totalErrors }}</p>
        </div>
        <div class="stat-card">
          <h4>Total Warnings</h4>
          <p>{{ stats.totalWarnings }}</p>
        </div>
        <div class="stat-card">
          <h4>Total Info</h4>
          <p>{{ stats.totalInfos }}</p>
        </div>
      </div>
    </div>

    <div v-if="logData" class="analysis-results">
      <h3>Analysis Results</h3>

      <div class="result-summary">
        <p><strong>Total Lines:</strong> {{ totalLines }}</p>
        <p><strong>Info Messages:</strong> {{ logData.infoCount }}</p>
        <p><strong>Warning Messages:</strong> {{ logData.warningCount }}</p>
        <p><strong>Error Messages:</strong> {{ logData.errorCount }}</p>
      </div>

      <div class="log-display">
        <div v-if="logData.errorMessages.length" class="log-section error">
          <h4>Error Messages ({{ logData.errorCount }})</h4>
          <ul>
            <li v-for="(msg, index) in logData.errorMessages" :key="'error-'+index">
              {{ msg }}
            </li>
          </ul>
        </div>

        <div v-if="logData.warningMessages.length" class="log-section warning">
          <h4>Warning Messages ({{ logData.warningCount }})</h4>
          <ul>
            <li v-for="(msg, index) in logData.warningMessages" :key="'warning-'+index">
              {{ msg }}
            </li>
          </ul>
        </div>

        <div v-if="logData.infoMessages.length" class="log-section info">
          <h4>Info Messages ({{ logData.infoCount }})</h4>
          <ul>
            <li v-for="(msg, index) in logData.infoMessages" :key="'info-'+index">
              {{ msg }}
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      selectedFormat: 'text',
      logData: null,
      stats: {
        totalAnalyses: 0,
        totalErrors: 0,
        totalWarnings: 0,
        totalInfos: 0
      }
    }
  },
  computed: {
    totalLines() {
      if (!this.logData) return 0;
      return this.logData.infoCount + this.logData.warningCount + this.logData.errorCount;
    }
  },
  methods: {
    async uploadLog() {
      const fileInput = this.$refs.fileInput;
      if (!fileInput.files.length) {
        alert('Please select a file before uploading.');
        return;
      }

      const formData = new FormData();
      formData.append('file', fileInput.files[0]);
      formData.append('format', this.selectedFormat);

      try {
        const response = await this.$axios.post('/api/logs/upload', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });

        this.logData = response.data;
        await this.fetchDashboardStats();
      } catch (error) {
        console.error('Upload error:', error);
        alert(`Upload failed: ${error.response?.data || error.message}`);
      }
    },
    async fetchDashboardStats() {
      try {
        const response = await this.$axios.get('/api/logs/stats');
        this.stats = response.data;
      } catch (error) {
        console.error('Error fetching stats:', error);
        // Initialize default stats if API fails
        this.stats = {
          totalAnalyses: 0,
          totalErrors: 0,
          totalWarnings: 0,
          totalInfos: 0
        };
      }
    }
  },
  created() {
    this.fetchDashboardStats();
  }
}
</script>

<style scoped>
.log-upload {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  font-family: Arial, sans-serif;
}

.upload-title {
  text-align: center;
  color: #2c3e50;
  margin-bottom: 20px;
}

.upload-form {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 30px;
}

.form-group {
  margin-bottom: 15px;
}

.format-select, .file-input {
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  width: 100%;
}

.upload-btn {
  background-color: #42b983;
  color: white;
  padding: 10px 10px;
  margin-top: 10px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

.upload-btn:hover {
  background-color: #3aa876;
}

.dashboard-section {
  background: #f0f8ff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 30px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
  margin-top: 15px;
}

.stat-card {
  background: white;
  padding: 15px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  text-align: center;
}

.analysis-results {
  margin-top: 30px;
}

.log-display {
  margin-top: 20px;
}

.log-section {
  padding: 15px;
  border-radius: 5px;
  margin-bottom: 20px;
}

.log-section.error {
  background-color: #ffebee;
  border-left: 4px solid #f44336;
}

.log-section.warning {
  background-color: #fff8e1;
  border-left: 4px solid #ffc107;
}

.log-section.info {
  background-color: #e8f5e9;
  border-left: 4px solid #4caf50;
}

ul {
  list-style-type: none;
  padding: 0;
}

li {
  padding: 8px;
  margin: 5px 0;
  background: white;
  border-radius: 3px;
}
</style>