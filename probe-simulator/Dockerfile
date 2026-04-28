FROM node:22-alpine
WORKDIR /app
COPY probe-simulator/package.json ./package.json
RUN npm install
COPY probe-simulator/src ./src
ENTRYPOINT ["npm", "run", "start"]
