import { useState } from "react";
import axios from "axios";
import ReactMarkdown from "react-markdown";
import "./DocumentUpload.css";

interface DocumentResponse {
  id: number;
  title: string;
  fileType: string;
  rawText: string;
  summary: string;
  uploadedAt: string;
}

function DocumentUpload() {
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [result, setResult] = useState<DocumentResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string>("");

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files.length > 0) {
      setSelectedFile(e.target.files[0]);
      setResult(null);
      setError("");
    }
  };

  const handleUpload = async () => {
    if (!selectedFile) {
      setError("Please select a file first.");
      return;
    }

    const formData = new FormData();
    formData.append("file", selectedFile);

    setLoading(true);
    setError("");

    try {
      const response = await axios.post<DocumentResponse>(
        "http://localhost:8080/api/documents/upload",
        formData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );
      setResult(response.data);
    } catch (err) {
      setError("Upload failed. Please check the file type and try again.");
      console.error("Upload error:", err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="upload-container">
      <h1>Document Summarizer</h1>
      <p className="upload-subtitle">
        Upload a PDF or Word document to get an instant AI-generated study summary.
      </p>

      <div className="upload-box">
        <label className="file-label">
          <input
            type="file"
            accept=".pdf,.docx"
            onChange={handleFileChange}
            className="file-input-hidden"
          />
          <span className="file-button">📄 Choose File</span>
          <span className="file-name">
            {selectedFile ? selectedFile.name : "No file selected"}
          </span>
        </label>

        <button
          className="upload-button"
          onClick={handleUpload}
          disabled={loading}
        >
          {loading ? "Processing..." : "Upload & Summarize"}
        </button>
      </div>

      {error && <p className="error-text">⚠️ {error}</p>}

      {loading && (
        <div className="loading-box">
          <div className="spinner"></div>
          <p>Extracting text and generating summary...</p>
        </div>
      )}

      {result && (
        <div className="result-box">
          <div className="result-header">
            <span className="file-icon">
              {result.fileType === "pdf" ? "📕" : "📘"}
            </span>
            <div>
              <h2>{result.title}</h2>
              <p className="file-meta">
                <span className="badge">{result.fileType.toUpperCase()}</span>
                Uploaded {new Date(result.uploadedAt).toLocaleString()}
              </p>
            </div>
          </div>

          <hr className="divider" />

          <h3 className="summary-heading">📝 Summary</h3>
          <div className="summary-content">
            <ReactMarkdown>{result.summary}</ReactMarkdown>
          </div>
        </div>
      )}
    </div>
  );
}

export default DocumentUpload;