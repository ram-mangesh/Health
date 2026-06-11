FROM node:20-alpine
WORKDIR /app

# Copy package files and install dependencies
COPY package*.json ./
RUN npm install

# Copy project files
COPY . .

# Expose Vite's default dev port
EXPOSE 5173

# Run Vite dev server, bound to all network interfaces
CMD ["npm", "run", "dev", "--", "--host"]
