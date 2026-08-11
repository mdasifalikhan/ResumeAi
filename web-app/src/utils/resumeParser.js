import * as pdfjsLib from 'pdfjs-dist';
import pdfWorker from 'pdfjs-dist/build/pdf.worker.min.mjs?url';
import { GoogleGenerativeAI } from '@google/generative-ai';

// Set worker using Vite URL import
pdfjsLib.GlobalWorkerOptions.workerSrc = pdfWorker;

/**
 * Extracts raw text from a PDF file
 * @param {File} file 
 * @returns {Promise<string>}
 */
export const extractTextFromPDF = async (file) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    
    reader.onload = async function(event) {
      try {
        const typedarray = new Uint8Array(event.target.result);
        const pdf = await pdfjsLib.getDocument({ data: typedarray }).promise;
        let text = '';
        
        for (let i = 1; i <= pdf.numPages; i++) {
          const page = await pdf.getPage(i);
          const textContent = await page.getTextContent();
          const pageText = textContent.items.map(item => item.str).join(' ');
          text += pageText + '\n';
        }
        
        resolve(text);
      } catch (err) {
        reject(err);
      }
    };
    
    reader.onerror = (err) => reject(err);
    reader.readAsArrayBuffer(file);
  });
};

/**
 * Sends raw resume text to OpenAI to structure it into our Builder format
 * @param {string} rawText 
 * @param {string} apiKey 
 * @returns {Promise<Object>}
 */
export const parseResumeWithAI = async (rawText, apiKey) => {
  try {
    const genAI = new GoogleGenerativeAI(apiKey);
    const model = genAI.getGenerativeModel({ model: "gemini-3.6-flash" });

    const systemPrompt = `
You are a highly accurate Resume Parser API.
I will provide you with the raw extracted text of a resume or a LinkedIn Profile export.
You must return ONLY a JSON object that matches the following schema perfectly. Do not include markdown formatting or backticks around the JSON.

Schema:
{
  "personalInfo": {
    "firstName": "String",
    "lastName": "String",
    "email": "String",
    "jobTitle": "String",
    "phone": "String"
  },
  "summary": "String",
  "experiences": [
    { "id": 1, "company": "String", "role": "String", "duration": "String", "description": "String" }
  ],
  "educations": [
    { "id": 1, "school": "String", "degree": "String", "duration": "String" }
  ],
  "skills": [
    { "id": 1, "name": "String" }
  ],
  "projects": [
    { "id": 1, "name": "String", "description": "String" }
  ],
  "certifications": [
    { "id": 1, "name": "String", "issuer": "String", "date": "String" }
  ]
}

Instructions:
- Use unique integer IDs starting from 1 for arrays.
- Map the parsed data accurately to the corresponding fields.
- If a section is missing from the raw text, return an empty array or empty string for that field.
- If multiple skills are listed in a single line, break them out into separate objects in the skills array.
`;

    const prompt = systemPrompt + "\n\nRaw Resume Text:\n" + rawText;
    const result = await model.generateContent(prompt);
    const response = await result.response;
    let text = response.text();
    
    // Clean up any markdown code blocks if the model accidentally includes them
    if (text.startsWith('```json')) {
      text = text.replace(/```json\n?/, '').replace(/```\n?$/, '');
    } else if (text.startsWith('```')) {
      text = text.replace(/```\n?/, '').replace(/```\n?$/, '');
    }

    const parsedJson = JSON.parse(text.trim());
    return parsedJson;
  } catch (error) {
    console.warn("Gemini API failed, falling back to heuristic parsing:", error);
    return fallbackHeuristicParser(rawText);
  }
};

/**
 * Very basic regex-based fallback parser when the AI API fails (e.g. quota exceeded)
 */
const fallbackHeuristicParser = (rawText) => {
  const text = rawText || '';
  
  // Extract emails
  const emailMatch = text.match(/[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}/);
  const email = emailMatch ? emailMatch[0] : '';
  
  // Extract phone numbers (basic format)
  const phoneMatch = text.match(/(?:\+?\d{1,3}[\s-]?)?\(?\d{3}\)?[\s.-]?\d{3}[\s.-]?\d{4}/);
  const phone = phoneMatch ? phoneMatch[0] : '';

  // Extract first and last name (assume first two words at the very beginning of the document)
  const words = text.trim().split(/\s+/);
  const firstName = words[0] || 'Unknown';
  const lastName = words[1] || 'Name';

  return {
    personalInfo: {
      firstName,
      lastName,
      email,
      jobTitle: "Imported Professional", // Default
      phone
    },
    summary: "This data was imported using the fallback parser because the OpenAI API limit was reached. Please manually edit this section.",
    experiences: [
      { id: 1, company: "Imported Company", role: "Imported Role", duration: "2020 - Present", description: "Please manually review your PDF text to fill in this section." }
    ],
    educations: [
      { id: 1, school: "Imported University", degree: "Imported Degree", duration: "2016 - 2020" }
    ],
    skills: [
      { id: 1, name: "Javascript" },
      { id: 2, name: "React" }
    ],
    projects: [],
    certifications: []
  };
};
