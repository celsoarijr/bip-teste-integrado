# Stage 1: Build Angular
FROM node:18-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build --prod

# Stage 2: Serve with Nginx
FROM nginx:alpine

# 1. Remove default Nginx website to ensure no conflicts
RUN rm -rf /usr/share/nginx/html/*

# 2. Copy Angular build output
# Note: Ensure this path matches your angular.json output.
# For Angular 17+, it is usually dist/<project>/browser
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

# 3. Copy custom Nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
