import FileUpload from "./components/FileUpload";
import FileList from "./components/FileList";
import "./App.css";

export default function App() {
  const reload = () => window.location.reload();
  return (
    <div className="container">
      <h2>File Sharing Demo</h2>
      <FileUpload onUploaded={reload} />
      <FileList />
    </div>
  );
}
