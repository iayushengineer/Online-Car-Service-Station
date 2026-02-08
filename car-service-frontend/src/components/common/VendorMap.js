import React, { useEffect, useRef, useState } from "react";
import { API_URL } from "../../config";
import "./VendorMap.css";

const DEFAULT_CENTER = { lat: 19.076, lng: 72.8777 }; // Mumbai
const DEFAULT_ZOOM = 12;

/**
 * Load Google Maps script by API key. Resolves when window.google.maps is ready.
 */
function loadGoogleMapsScript(apiKey) {
  if (window.google && window.google.maps) return Promise.resolve();
  return new Promise((resolve, reject) => {
    const script = document.createElement("script");
    script.src = `https://maps.googleapis.com/maps/api/js?key=${apiKey}&libraries=places`;
    script.async = true;
    script.defer = true;
    script.onload = () => resolve();
    script.onerror = () => reject(new Error("Failed to load Google Maps"));
    document.head.appendChild(script);
  });
}

export default function VendorMap() {
  const mapRef = useRef(null);
  const mapInstanceRef = useRef(null);
  const markersRef = useRef([]);
  const [vendors, setVendors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [mapReady, setMapReady] = useState(false);

  const apiKey = process.env.REACT_APP_GOOGLE_MAPS_API_KEY;

  // Fetch vendors for map (public endpoint)
  useEffect(() => {
    fetch(`${API_URL}/home/vendors/map`)
      .then((res) => res.json())
      .then((data) => {
        if (data.data && Array.isArray(data.data)) {
          setVendors(data.data);
        } else {
          setVendors([]);
        }
      })
      .catch((err) => {
        setError("Could not load vendor locations.");
        setVendors([]);
      })
      .finally(() => setLoading(false));
  }, []);

  // Load Google Maps and init map when API key and container exist
  useEffect(() => {
    if (!apiKey) {
      setError("Google Maps API key is not set. Add REACT_APP_GOOGLE_MAPS_API_KEY to .env");
      return;
    }
    if (!mapRef.current) return;

    loadGoogleMapsScript(apiKey)
      .then(() => {
        const map = new window.google.maps.Map(mapRef.current, {
          center: DEFAULT_CENTER,
          zoom: DEFAULT_ZOOM,
          mapTypeControl: true,
          streetViewControl: false,
          fullscreenControl: true,
          zoomControl: true,
        });
        mapInstanceRef.current = map;
        setMapReady(true);
      })
      .catch((err) => {
        setError("Failed to load Google Maps. Check your API key and network.");
      });
  }, [apiKey]);

  // Add markers when map is ready and vendors are loaded
  useEffect(() => {
    if (!mapReady || !mapInstanceRef.current || !window.google) return;

    const map = mapInstanceRef.current;
    const bounds = new window.google.maps.LatLngBounds();
    const vendorsWithCoords = vendors.filter(
      (v) => v.latitude != null && v.longitude != null && !Number.isNaN(v.latitude) && !Number.isNaN(v.longitude)
    );

    // Clear previous markers
    markersRef.current.forEach((m) => m.setMap(null));
    markersRef.current = [];

    if (vendorsWithCoords.length === 0) {
      map.setCenter(DEFAULT_CENTER);
      map.setZoom(DEFAULT_ZOOM);
      return;
    }

    const infoWindow = new window.google.maps.InfoWindow();

    vendorsWithCoords.forEach((vendor) => {
      const position = { lat: Number(vendor.latitude), lng: Number(vendor.longitude) };
      const marker = new window.google.maps.Marker({
        position,
        map,
        title: vendor.name,
      });
      bounds.extend(position);

      marker.addListener("click", () => {
        const content = `
          <div class="vendor-info-window">
            <strong>${escapeHtml(vendor.name)}</strong><br/>
            ${vendor.address ? `<span>${escapeHtml(vendor.address)}</span><br/>` : ""}
            ${vendor.contact ? `<span>📞 ${escapeHtml(vendor.contact)}</span>` : ""}
          </div>
        `;
        infoWindow.setContent(content);
        infoWindow.open(map, marker);
      });

      markersRef.current.push(marker);
    });

    if (vendorsWithCoords.length > 0) {
      map.fitBounds(bounds);
      if (vendorsWithCoords.length === 1) {
        map.setZoom(14);
      }
    }
  }, [mapReady, vendors]);

  if (error) {
    return (
      <div className="vendor-map-container">
        <div className="vendor-map-error alert alert-warning">
          {error}
        </div>
      </div>
    );
  }

  return (
    <div className="vendor-map-container">
      <h4 className="vendor-map-title">Find nearby service centres</h4>
      <p className="vendor-map-subtitle">
        Click a pin to see vendor name, address and contact.
      </p>
      {loading && <div className="vendor-map-loading">Loading map…</div>}
      <div
        ref={mapRef}
        className="vendor-map"
        style={{ display: loading ? "none" : "block" }}
      />
      {!loading && vendors.length === 0 && (
        <div className="vendor-map-empty text-muted">No vendor locations to show.</div>
      )}
    </div>
  );
}

function escapeHtml(text) {
  if (!text) return "";
  const div = document.createElement("div");
  div.textContent = text;
  return div.innerHTML;
}
